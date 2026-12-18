#!/bin/bash
for i in 0 1 2; do
  docker exec vault vault operator unseal $(jq -r ".unseal_keys_b64[$i]" init-keys.json)
done