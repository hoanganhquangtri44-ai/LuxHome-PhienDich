# Vietnamese speech recognition — Quảng Trị
Use vi-VN for Vietnamese recognition. Restrict automatic recognition to the selected pair where supported; provide manual fallback.
Preserve original transcript. Do not blindly replace dialect words. Interpret mô, tê, răng, rứa, ni, nớ, chi in context. Preserve amounts, units, names, addresses, negation and uncertainty. Never silently invent missing numbers.
## Acceptance fixtures (text only; recorded audio tests still required)
- Căn ni giá mười lăm triệu một tháng. => This apartment costs 15 million dong per month.
- Nhà ni ở mô? => Where is this house?
- Răng tiền cọc lại hai tháng? => Why is the deposit two months?
- Căn nớ có ba phòng ngủ không? => Does that apartment have three bedrooms?
- Giá ni chưa bao gồm tiền điện. => This price does not include electricity.
## Device validation
Record consented samples from the intended speaker on the Samsung target device, in quiet and noisy environments. Compare verbatim transcription and translated meaning; separately measure number and unit errors. Test playback guard and automatic restart. Do not claim dialect-specific accuracy until measured. Android recognizer availability and dialect adaptation depend on the installed recognition service. ML Kit translation does not itself improve acoustic recognition.
