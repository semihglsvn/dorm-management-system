#!/usr/bin/env bash
set -euo pipefail

API_URL="${API_URL:-http://localhost:8080/api}"
ADMIN_PASS="${ADMIN_PASS:-admin123}"

curl -s -o /dev/null -X POST "$API_URL/auth/register" \
  -H "Content-Type: application/json" \
  -d "{
    \"role\": \"STAFF\",
    \"username\": \"admin\",
    \"email\": \"admin@yurt.local\",
    \"password\": \"$ADMIN_PASS\",
    \"phone\": \"05550000000\",
    \"staffNumber\": \"STF-000\",
    \"firstName\": \"Sistem\",
    \"lastName\": \"Yoneticisi\",
    \"title\": \"Yurt Yoneticisi\"
  }" || true

TOKEN=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"identifier\": \"admin\", \"password\": \"$ADMIN_PASS\"}" \
  | python3 -c "import sys, json; print(json.load(sys.stdin)['token'])")

ROOMS=(
  '{"buildingName":"A Blok","roomNumber":"101","capacity":1,"features":"Tek kisilik, calisma masasi"}'
  '{"buildingName":"A Blok","roomNumber":"102","capacity":2,"features":"Cift kisilik, balkonlu"}'
  '{"buildingName":"A Blok","roomNumber":"103","capacity":2,"features":"Cift kisilik, banyolu"}'
  '{"buildingName":"A Blok","roomNumber":"201","capacity":3,"features":"Uc kisilik, genis dolap"}'
  '{"buildingName":"A Blok","roomNumber":"202","capacity":3,"features":"Uc kisilik, sessiz kat"}'
  '{"buildingName":"A Blok","roomNumber":"203","capacity":4,"features":"Dort kisilik, ogrenci odasi"}'
  '{"buildingName":"B Blok","roomNumber":"101","capacity":2,"features":"Cift kisilik, zemin kat"}'
  '{"buildingName":"B Blok","roomNumber":"102","capacity":4,"features":"Dort kisilik, ranzali"}'
  '{"buildingName":"B Blok","roomNumber":"103","capacity":4,"features":"Dort kisilik, balkonlu"}'
  '{"buildingName":"B Blok","roomNumber":"201","capacity":6,"features":"Alti kisilik, kogus tipi"}'
  '{"buildingName":"B Blok","roomNumber":"202","capacity":6,"features":"Alti kisilik, banyolu"}'
  '{"buildingName":"B Blok","roomNumber":"301","capacity":1,"features":"Tek kisilik, ust kat"}'
)

for room in "${ROOMS[@]}"; do
  curl -s -o /dev/null -w "Room %{http_code}: $room\n" \
    -X POST "$API_URL/rooms" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d "$room"
done