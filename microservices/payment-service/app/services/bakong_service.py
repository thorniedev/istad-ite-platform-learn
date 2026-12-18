from io import BytesIO
import httpx
import qrcode
from bakong_khqr import KHQR
from fastapi import HTTPException, status
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.config import get_settings
from app.models.payment_model import Payment
from app.schemas.payment_schema import CreatePaymentRequest

from decimal import Decimal
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont, ImageOps
from qrcode.image.styledpil import StyledPilImage
from qrcode.image.styles.colormasks import SolidFillColorMask
from qrcode.image.styles.moduledrawers.pil import RoundedModuleDrawer

settings = get_settings()


class BakongService:
    def __init__(self, db: AsyncSession):
        self.db = db
        # ដំណើរការបង្កើត KHQR អាចធ្វើ Offline បាន (ទោះ BAKONG_API_TOKEN នៅទទេក៏ដោយ)
        self.khqr = KHQR(settings.BAKONG_API_TOKEN or None)

    async def get_by_order_id(self, order_id: str) -> Payment | None:
        result = await self.db.execute(
            select(Payment).where(Payment.order_id == order_id)
        )
        return result.scalar_one_or_none()

    # ១. បង្កើត Bakong KHQR String + MD5 ហើយរក្សាទុកក្នុង PostgreSQL
    async def create_khqr_payment(self, req: CreatePaymentRequest) -> Payment:
        currency = req.currency.upper()
        if currency not in ("USD", "KHR"):
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail="Bakong KHQR គាំទ្រតែរូបិយប័ណ្ណ 'USD' ឬ 'KHR' ប៉ុណ្ណោះ",
            )

        existing = await self.get_by_order_id(req.order_id)
        if existing:
            # ការពារកុំឱ្យបង្កើត QR ថ្មីលើ Order ដែលបានទូទាត់ជោគជ័យរួចហើយ
            if existing.status == "SUCCEEDED":
                raise HTTPException(
                    status_code=status.HTTP_400_BAD_REQUEST,
                    detail=f"Order '{req.order_id}' ត្រូវបានទូទាត់រួចរាល់ហើយ",
                )

            # បើ Order កំពុង PENDING ជាមួយ Bakong ហើយទឹកប្រាក់ និងរូបិយប័ណ្ណដដែល
            # -> ត្រឡប់ QR និង MD5 ចាស់មកវិញភ្លាម (កុំបង្កើតថ្មីជាន់លើ MD5 ដែលភ្ញៀវអាចកំពុង Scan)
            if (
                    existing.provider == "BAKONG"
                    and existing.status == "PENDING"
                    and existing.bakong_qr_string
                    and existing.bakong_md5
                    and round(float(existing.amount), 2) == round(float(req.amount), 2)
                    and existing.currency.upper() == currency
            ):
                return existing

        # KHR ត្រូវជាលេខគត់ (ឧ. 4000), USD អាចមានក្បៀស ២ ខ្ទង់ (ឧ. 10.50)
        amount_value = int(req.amount) if currency == "KHR" else round(float(req.amount), 2)

        try:
            qr_result = self.khqr.create_qr(
                account_id=settings.BAKONG_ACCOUNT_ID,
                merchant_name=settings.BAKONG_MERCHANT_NAME,
                merchant_city=settings.BAKONG_MERCHANT_CITY,
                amount=amount_value,
                currency=currency,
                store_label=settings.BAKONG_MERCHANT_NAME,
                phone_number=settings.BAKONG_PHONE_NUMBER,
                bill_number=req.order_id[:25],  # ស្តង់ដារ EMVCo កំណត់អតិបរមា 25 តួអក្សរ
                terminal_label="Online-01",
                static=False,  # Dynamic QR (ជាប់ចំនួនទឹកប្រាក់ស្រាប់)
            )
            if not qr_result:
                raise ValueError("KHQR generator returned empty result")

            qr_string = str(qr_result)
            md5_hash = self.khqr.generate_md5(qr_string)
        except Exception as e:
            raise HTTPException(
                status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
                detail=f"មិនអាចបង្កើត Bakong KHQR បានទេ: {str(e)}",
            )

        if existing:
            # ករណី Order ចាស់ធ្លាប់ FAILED ឬប្តូរទឹកប្រាក់/Provider ថ្មី -> Update ទិន្នន័យថ្មី
            existing.provider = "BAKONG"
            existing.customer_email = req.customer_email
            existing.amount = req.amount
            existing.currency = currency.lower()
            existing.bakong_qr_string = qr_string
            existing.bakong_md5 = md5_hash
            existing.stripe_session_id = None
            existing.stripe_payment_intent_id = None
            existing.checkout_url = None
            existing.status = "PENDING"
            existing.failure_reason = None
            payment = existing
        else:
            payment = Payment(
                order_id=req.order_id,
                customer_email=req.customer_email,
                amount=req.amount,
                currency=currency.lower(),
                provider="BAKONG",
                bakong_qr_string=qr_string,
                bakong_md5=md5_hash,
                status="PENDING",
            )
            self.db.add(payment)

        await self.db.commit()
        await self.db.refresh(payment)
        return payment

    # 2. បម្លែង KHQR String ទៅជារូបភាព PNG (bytes) ដើម្បីបង្ហាញលើ Bruno / Browser
    # @staticmethod
    # def generate_qr_image_bytes(qr_string: str) -> bytes:
    #     qr = qrcode.QRCode(
    #         version=1,
    #         error_correction=qrcode.constants.ERROR_CORRECT_M,
    #         box_size=10,
    #         border=4,
    #     )
    #     qr.add_data(qr_string)
    #     qr.make(fit=True)
    #
    #     img = qr.make_image(fill_color="black", back_color="white")
    #     buffer = BytesIO()
    #     img.save(buffer, format="PNG")
    #     return buffer.getvalue()

    @staticmethod
    def _load_font(size: int, bold: bool = False) -> ImageFont.FreeTypeFont | ImageFont.ImageFont:
        font_candidates = (
            [
                "/System/Library/Fonts/Supplemental/Arial Bold.ttf",
                "/System/Library/Fonts/Helvetica.ttc",
                "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
            ]
            if bold
            else [
                "/System/Library/Fonts/Supplemental/Arial.ttf",
                "/System/Library/Fonts/Helvetica.ttc",
                "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
            ]
        )
        for path in font_candidates:
            if Path(path).exists():
                try:
                    return ImageFont.truetype(path, size=size)
                except OSError:
                    continue
        try:
            return ImageFont.load_default(size=size)
        except TypeError:
            return ImageFont.load_default()

    # បម្លែង KHQR String ទៅជារូបភាព PNG ដែលមាន Style + Logo នៅកណ្តាល + ស៊ុម KHQR Card
    @classmethod
    def generate_qr_image_bytes(
            cls,
            qr_string: str,
            amount: Decimal | float | None = None,
            currency: str = "USD",
            merchant_name: str | None = None,
            with_card: bool = True,
    ) -> bytes:
        # ពណ៌ Brand (អ្នកអាចប្តូរតាមចិត្ត៖ ក្រហម Bakong = (225, 35, 46))
        HEADER_COLOR = (225, 35, 46)       # ពណ៌ក្បាលប័ណ្ណ KHQR
        QR_DOT_COLOR = (17, 24, 39)        # ពណ៌គ្រាប់ QR (ខ្មៅចាស់ស្អាត ងាយ Scan)

        # a. បង្កើត QR ជាមួយ ERROR_CORRECT_H (30%) និងគ្រាប់រាងមូល (Rounded)
        qr = qrcode.QRCode(
            version=None,
            error_correction=qrcode.constants.ERROR_CORRECT_H,
            box_size=10,
            border=2,
        )
        qr.add_data(qr_string)
        qr.make(fit=True)

        qr_img = qr.make_image(
            image_factory=StyledPilImage,
            module_drawer=RoundedModuleDrawer(),
            eye_drawer=RoundedModuleDrawer(),
            color_mask=SolidFillColorMask(
                back_color=(255, 255, 255),
                front_color=QR_DOT_COLOR,
            ),
        ).get_image().convert("RGBA")

        qr_w, qr_h = qr_img.size

        # b. ដាក់រង្វង់ផ្ទៃស + Logo នៅចំកណ្តាល QR (ទំហំ ~21% នៃ QR)
        logo_size = int(qr_w * 0.21)
        badge_size = int(logo_size * 1.24)
        cx, cy = qr_w // 2, qr_h // 2

        draw_qr = ImageDraw.Draw(qr_img)
        badge_box = [
            cx - badge_size // 2,
            cy - badge_size // 2,
            cx + badge_size // 2,
            cy + badge_size // 2,
            ]
        draw_qr.ellipse(badge_box, fill=(255, 255, 255, 255))

        logo_path = Path(__file__).resolve().parent.parent / "assets" / "logo.png"
        if logo_path.exists():
            # បើមាន File app/assets/logo.png -> ដាក់ Logo ផ្ទាល់ខ្លួននៅកណ្តាល
            logo = Image.open(logo_path).convert("RGBA")
            logo = ImageOps.contain(logo, (logo_size, logo_size), Image.Resampling.LANCZOS)
            logo_pos = (cx - logo.width // 2, cy - logo.height // 2)
            qr_img.paste(logo, logo_pos, logo)
        else:
            # បើមិនទាន់ដាក់ logo.png -> គូរសញ្ញា $ ឬ KHR ក្នុងរង្វង់ពណ៌ Brand ជំនួស
            inner_box = [
                cx - logo_size // 2,
                cy - logo_size // 2,
                cx + logo_size // 2,
                cy + logo_size // 2,
                ]
            draw_qr.ellipse(inner_box, fill=HEADER_COLOR + (255,))
            symbol = "$" if currency.upper() == "USD" else "KHR"
            sym_font = cls._load_font(int(logo_size * (0.55 if symbol == "$" else 0.32)), bold=True)
            bbox = draw_qr.textbbox((0, 0), symbol, font=sym_font)
            tw, th = bbox[2] - bbox[0], bbox[3] - bbox[1]
            draw_qr.text(
                (cx - tw // 2 - bbox[0], cy - th // 2 - bbox[1]),
                symbol,
                fill=(255, 255, 255, 255),
                font=sym_font,
            )

        # បើមិនយកស៊ុមប័ណ្ណ (style=qr) -> ត្រឡប់តែ QR ដែលមាន Logo
        if not with_card:
            buffer = BytesIO()
            qr_img.convert("RGB").save(buffer, format="PNG")
            return buffer.getvalue()

        # c. គូរស៊ុមប័ណ្ណ KHQR Card (ក្បាលក្រហម + ឈ្មោះហាង + ចំនួនលុយ + QR)
        pad_x = 44
        header_h = 84
        info_h = 122
        footer_h = 52
        card_w = qr_w + pad_x * 2
        card_h = header_h + info_h + qr_h + footer_h

        card = Image.new("RGBA", (card_w, card_h), (255, 255, 255, 255))
        draw = ImageDraw.Draw(card)

        # 1. ក្បាលប័ណ្ណពណ៌ក្រហម KHQR
        draw.rectangle([0, 0, card_w, header_h], fill=HEADER_COLOR + (255,))
        title_font = cls._load_font(34, bold=True)
        title_text = "KHQR"
        tb = draw.textbbox((0, 0), title_text, font=title_font)
        draw.text(
            ((card_w - (tb[2] - tb[0])) // 2, (header_h - (tb[3] - tb[1])) // 2 - tb[1]),
            title_text,
            fill=(255, 255, 255, 255),
            font=title_font,
        )

        # 2. ឈ្មោះហាង និងទឹកប្រាក់
        shop_name = merchant_name or settings.BAKONG_MERCHANT_NAME
        name_font = cls._load_font(22, bold=False)
        amount_font = cls._load_font(38, bold=True)

        draw.text((pad_x, header_h + 20), shop_name, fill=(75, 85, 99, 255), font=name_font)

        if amount is not None:
            curr = currency.upper()
            amount_str = f"{int(amount):,} KHR" if curr == "KHR" else f"$ {float(amount):,.2f}"
            draw.text((pad_x, header_h + 54), amount_str, fill=(17, 24, 39, 255), font=amount_font)

        # 3. បន្ទាត់ដាច់ៗខណ្ឌចែក (Dashed Line)
        line_y = header_h + info_h - 8
        for x in range(pad_x, card_w - pad_x, 16):
            draw.line([(x, line_y), (min(x + 8, card_w - pad_x), line_y)], fill=(209, 213, 219, 255), width=2)

        # 4. បិទ QR ចូលក្នុងប័ណ្ណ
        card.paste(qr_img, (pad_x, header_h + info_h), qr_img)

        # 5. អក្សរខាងក្រោម
        footer_font = cls._load_font(16, bold=False)
        footer_text = "Scan with Bakong, ABA, ACLEDA, or any KHQR App"
        fb = draw.textbbox((0, 0), footer_text, font=footer_font)
        draw.text(
            ((card_w - (fb[2] - fb[0])) // 2, header_h + info_h + qr_h + 12),
            footer_text,
            fill=(107, 114, 128, 255),
            font=footer_font,
        )

        buffer = BytesIO()
        card.convert("RGB").save(buffer, format="PNG")
        return buffer.getvalue()

    # ផ្ទៀងផ្ទាត់ស្ថានភាពលុយចូលតាមរយៈ Bakong Open API (check_transaction_by_md5)
    async def verify_khqr_payment(self, order_id: str) -> dict:
        payment = await self.get_by_order_id(order_id)
        if not payment or payment.provider != "BAKONG" or not payment.bakong_md5:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"រកមិនឃើញប្រតិបត្តិការ Bakong KHQR សម្រាប់ Order '{order_id}' ទេ",
            )

        # បើធ្លាប់ផ្ទៀងផ្ទាត់ថា SUCCEEDED រួចហើយ -> មិនបាច់ហៅ Bakong API ម្តងទៀតទេ
        if payment.status == "SUCCEEDED":
            return {
                "order_id": payment.order_id,
                "status": payment.status,
                "paid": True,
                "message": "ការទូទាត់ត្រូវបានបញ្ជាក់រួចរាល់ហើយ",
                "bakong_md5": payment.bakong_md5,
            }

        if not settings.BAKONG_API_TOKEN:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail="មិនទាន់មាន BAKONG_API_TOKEN ក្នុង .env ទេ (សូមចុះឈ្មោះយក Token នៅ https://api-bakong.nbc.gov.kh/register)",
            )

        url = f"{settings.BAKONG_API_URL.rstrip('/')}/check_transaction_by_md5"
        headers = {
            "Authorization": f"Bearer {settings.BAKONG_API_TOKEN}",
            "Content-Type": "application/json",
        }

        try:
            async with httpx.AsyncClient(timeout=10.0) as client:
                res = await client.post(
                    url,
                    json={"md5": payment.bakong_md5},
                    headers=headers,
                )
        except httpx.RequestError as e:
            raise HTTPException(
                status_code=status.HTTP_502_BAD_GATEWAY,
                detail=f"មិនអាចភ្ជាប់ទៅ Bakong Open API បានទេ: {str(e)}",
            )

        if res.status_code == 401:
            raise HTTPException(
                status_code=status.HTTP_502_BAD_GATEWAY,
                detail="BAKONG_API_TOKEN មិនត្រឹមត្រូវ ឬផុតកំណត់ហើយ (401 Unauthorized)",
            )

        if res.status_code != 200:
            raise HTTPException(
                status_code=status.HTTP_502_BAD_GATEWAY,
                detail=f"Bakong API ឆ្លើយតប Error ({res.status_code}): {res.text}",
            )

        body = res.json()
        response_code = body.get("responseCode")
        tx_data = body.get("data")

        # responseCode == 0 និងមាន data មានន័យថាភ្ញៀវបានផ្ទេរលុយជោគជ័យ!
        if response_code == 0 and tx_data:
            paid_amount = float(tx_data.get("amount", 0))
            expected_amount = float(payment.amount)
            paid_currency = str(tx_data.get("currency", "")).upper()
            expected_currency = payment.currency.upper()

            # ផ្ទៀងផ្ទាត់ទឹកប្រាក់ និងរូបិយប័ណ្ណ (ការពារការក្លែងបន្លំផ្ទេរលុយតិចជាងតម្លៃពិត)
            if abs(paid_amount - expected_amount) > 0.01 or paid_currency != expected_currency:
                payment.status = "FAILED"
                payment.failure_reason = (
                    f"Amount/Currency mismatch: paid {paid_amount} {paid_currency}, "
                    f"expected {expected_amount} {expected_currency}"
                )
                await self.db.commit()
                return {
                    "order_id": payment.order_id,
                    "status": payment.status,
                    "paid": False,
                    "message": payment.failure_reason,
                    "bakong_data": tx_data,
                }

            payment.status = "SUCCEEDED"
            await self.db.commit()
            await self.db.refresh(payment)
            return {
                "order_id": payment.order_id,
                "status": payment.status,
                "paid": True,
                "message": "ការទូទាត់តាម Bakong KHQR ជោគជ័យ!",
                "bakong_md5": payment.bakong_md5,
                "bakong_data": tx_data,
            }

        # responseCode == 1 -> មិនទាន់រកឃើញប្រតិបត្តិការ (ភ្ញៀវមិនទាន់ផ្ទេរលុយ)
        return {
            "order_id": payment.order_id,
            "status": payment.status,
            "paid": False,
            "message": body.get("responseMessage", "មិនទាន់ទទួលបានការទូទាត់នៅឡើយទេ"),
            "bakong_md5": payment.bakong_md5,
        }