# Vietnamese recognition requirements

Default Vietnamese locale: vi-VN. Use the selected language pair for recognition where the installed Android recognition service supports it. Do not claim dialect-specific acoustic support unless verified on the device.

Preserve original transcripts. Do not silently replace numbers, addresses, names, dates, deposits, units or contract terms. Contextual interpretation of regional vocabulary (mô, tê, răng, rứa, ni, nớ) must not overwrite the original transcript. Ambiguous results should be repeated or confirmed rather than invented.

## Acceptance tests (not yet executed)
- Quảng Trị speaker: “Căn ni giá mười lăm triệu một tháng.” Expected meaning: this property rents for 15 million VND monthly.
- “Nhà ni ở mô?” Expected meaning: where is this house?
- “Răng tiền cọc hai tháng rứa?” Expected meaning: why is the deposit two months?
- “Diện tích sáu mươi chín mét vuông.” Preserve 69 square metres.
- Test quiet room, reverberant empty apartment, street noise, and playback guard.
- Test all seven supported languages, manual fallback, and recognition service availability on Samsung Galaxy S25 Ultra.

No dialect-specific model is implemented or validated by this specification. Avoid claiming accuracy percentages without measured results.
