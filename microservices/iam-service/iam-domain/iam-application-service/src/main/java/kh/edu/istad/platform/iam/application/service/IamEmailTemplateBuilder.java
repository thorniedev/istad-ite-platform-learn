package kh.edu.istad.platform.iam.application.service;

import java.time.Year;

public final class IamEmailTemplateBuilder {

    private IamEmailTemplateBuilder() {}

    /**
     * Builds a standard ISTAD IAM HTML email with an optional highlighted code/OTP box and CTA button.
     */
    public static String buildCodeEmail(
            String title,
            String recipientName,
            String introLine,
            String highlightText,
            String codeLabel,
            String codeValue,
            String expiryNote,
            String ctaLabel,
            String ctaUrl,
            String footerNote
    ) {
        String safeName = escapeHtml(recipientName != null && !recipientName.isBlank() ? recipientName : "there");
        String safeHighlight = (highlightText != null && !highlightText.isBlank())
                ? " <span style=\"color:#4f46e5;font-weight:600;\">" + escapeHtml(highlightText) + "</span>"
                : "";

        String ctaBlock = (ctaLabel != null && ctaUrl != null && !ctaUrl.isBlank())
                ? """
                  <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="margin:24px 0 18px 0;">
                    <tr>
                      <td align="center">
                        <a href="{{CTA_URL}}" target="_blank" style="display:inline-block;background-color:#4f46e5;color:#ffffff;text-decoration:none;font-size:14px;font-weight:600;padding:12px 28px;border-radius:10px;">
                          {{CTA_LABEL}} &rarr;
                        </a>
                      </td>
                    </tr>
                  </table>
                  """
                .replace("{{CTA_URL}}", escapeHtml(ctaUrl))
                .replace("{{CTA_LABEL}}", escapeHtml(ctaLabel))
                : "";

        String codeBlock = """
                <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="margin:24px 0;background-color:#f1f5f9;border:1px dashed #cbd5e1;border-radius:12px;">
                  <tr>
                    <td align="center" style="padding:20px 16px;">
                      <div style="font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:1.2px;color:#64748b;margin-bottom:8px;">
                        {{CODE_LABEL}}
                      </div>
                      <div style="font-family:'SFMono-Regular',Consolas,'Liberation Mono',Menlo,monospace;font-size:32px;font-weight:800;letter-spacing:8px;color:#10153f;padding-left:8px;">
                        {{CODE_VALUE}}
                      </div>
                      <div style="margin-top:10px;font-size:12px;color:#64748b;">
                        {{EXPIRY_NOTE}}
                      </div>
                    </td>
                  </tr>
                </table>
                """
                .replace("{{CODE_LABEL}}", escapeHtml(codeLabel))
                .replace("{{CODE_VALUE}}", escapeHtml(codeValue))
                .replace("{{EXPIRY_NOTE}}", escapeHtml(expiryNote));

        String body = """
                <h1 style="margin:0 0 10px 0;font-size:22px;font-weight:700;color:#0f172a;letter-spacing:-0.3px;">
                  {{TITLE}}
                </h1>
                <p style="margin:0 0 20px 0;font-size:14px;line-height:1.6;color:#475569;">
                  Hello <strong style="color:#0f172a;">{{NAME}}</strong>,<br/>
                  {{INTRO}}{{HIGHLIGHT}}
                </p>
                {{CODE_BLOCK}}
                {{CTA_BLOCK}}
                <p style="margin:0;font-size:12px;line-height:1.6;color:#64748b;">
                  {{FOOTER_NOTE}}
                </p>
                """
                .replace("{{TITLE}}", escapeHtml(title))
                .replace("{{NAME}}", safeName)
                .replace("{{INTRO}}", escapeHtml(introLine))
                .replace("{{HIGHLIGHT}}", safeHighlight)
                .replace("{{CODE_BLOCK}}", codeBlock)
                .replace("{{CTA_BLOCK}}", ctaBlock)
                .replace("{{FOOTER_NOTE}}", escapeHtml(footerNote));

        return wrapLayout(title, body);
    }

    /**
     * Builds a standard ISTAD IAM security alert/notification email (e.g., 2FA enabled/disabled).
     */
    public static String buildNoticeEmail(
            String title,
            String recipientName,
            String badgeText,
            String badgeBg,
            String badgeColor,
            String messageLine,
            String ctaLabel,
            String ctaUrl
    ) {
        String safeName = escapeHtml(recipientName != null && !recipientName.isBlank() ? recipientName : "there");
        String ctaBlock = (ctaLabel != null && ctaUrl != null && !ctaUrl.isBlank())
                ? """
                  <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="margin:24px 0 18px 0;">
                    <tr>
                      <td align="center">
                        <a href="{{CTA_URL}}" target="_blank" style="display:inline-block;background-color:#4f46e5;color:#ffffff;text-decoration:none;font-size:14px;font-weight:600;padding:12px 28px;border-radius:10px;">
                          {{CTA_LABEL}} &rarr;
                        </a>
                      </td>
                    </tr>
                  </table>
                  """
                .replace("{{CTA_URL}}", escapeHtml(ctaUrl))
                .replace("{{CTA_LABEL}}", escapeHtml(ctaLabel))
                : "";

        String body = """
                <div style="margin-bottom:14px;">
                  <span style="display:inline-block;padding:4px 10px;border-radius:9999px;font-size:11px;font-weight:700;letter-spacing:0.5px;background-color:{{BADGE_BG}};color:{{BADGE_COLOR}};">
                    {{BADGE_TEXT}}
                  </span>
                </div>
                <h1 style="margin:0 0 10px 0;font-size:22px;font-weight:700;color:#0f172a;letter-spacing:-0.3px;">
                  {{TITLE}}
                </h1>
                <p style="margin:0 0 18px 0;font-size:14px;line-height:1.6;color:#475569;">
                  Hello <strong style="color:#0f172a;">{{NAME}}</strong>,<br/>
                  {{MESSAGE}}
                </p>
                {{CTA_BLOCK}}
                <p style="margin:16px 0 0 0;font-size:12px;line-height:1.6;color:#64748b;">
                  If you did not authorize this change, please contact an ISTAD IAM administrator immediately.
                </p>
                """
                .replace("{{BADGE_BG}}", badgeBg)
                .replace("{{BADGE_COLOR}}", badgeColor)
                .replace("{{BADGE_TEXT}}", escapeHtml(badgeText))
                .replace("{{TITLE}}", escapeHtml(title))
                .replace("{{NAME}}", safeName)
                .replace("{{MESSAGE}}", escapeHtml(messageLine))
                .replace("{{CTA_BLOCK}}", ctaBlock);

        return wrapLayout(title, body);
    }

    private static String wrapLayout(String pageTitle, String innerBodyHtml) {
        String template = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8" />
                  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                  <title>{{PAGE_TITLE}}</title>
                </head>
                <body style="margin:0;padding:0;background-color:#f8fafc;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,Helvetica,Arial,sans-serif;color:#0f172a;">
                  <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="background-color:#f8fafc;padding:36px 16px;">
                    <tr>
                      <td align="center">
                        <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="max-width:520px;background-color:#ffffff;border:1px solid #e2e8f0;border-radius:16px;overflow:hidden;box-shadow:0 4px 16px rgba(15,23,42,0.04);">
                          <tr>
                            <td style="background-color:#10153f;padding:24px 32px;">
                              <table role="presentation" cellspacing="0" cellpadding="0">
                                <tr>
                                  <td style="width:44px;height:44px;background-color:#ffffff;border-radius:9999px;padding:2px;text-align:center;vertical-align:middle;">
                                    <img src="https://res.cloudinary.com/dsmqsivcj/image/upload/w_128,h_128,c_fit/v1780286128/c4lgj7uipplt47mergga.png" alt="ISTAD" width="40" height="40" style="display:block;width:40px;height:40px;border-radius:9999px;border:0;" />
                                  </td>
                                  <td style="padding-left:14px;">
                                    <div style="color:#ffffff;font-size:17px;font-weight:700;letter-spacing:-0.2px;">ISTAD IAM</div>
                                    <div style="color:#a5b4fc;font-size:12px;font-weight:500;">Identity &amp; Access Management</div>
                                  </td>
                                </tr>
                              </table>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:32px;">
                              {{INNER_BODY}}
                            </td>
                          </tr>
                          <tr>
                            <td style="background-color:#f8fafc;border-top:1px solid #e2e8f0;padding:18px 32px;text-align:center;">
                              <p style="margin:0;font-size:11px;color:#94a3b8;">
                                &copy; {{YEAR}} ISTAD Identity &amp; Access Management. Secured with OAuth 2.1 &amp; OIDC.
                              </p>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """;
        return template
                .replace("{{PAGE_TITLE}}", escapeHtml(pageTitle))
                .replace("{{INNER_BODY}}", innerBodyHtml)
                .replace("{{YEAR}}", String.valueOf(Year.now().getValue()));
    }

    public static String escapeHtml(String input) {
        if (input == null) return "";
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}