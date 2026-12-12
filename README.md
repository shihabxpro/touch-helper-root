# Touch Helper (Root)

স্ক্রিনের ওপরের অংশের টাচ কাজ না করলে নিয়ন্ত্রণের জন্য Android অ্যাপ (Jetpack Compose, Kotlin)।

## কী আছে
- **Floating bubble overlay**: স্ক্রিনের ওপর ভাসমান বাটন; টেনে সরানো যায়, ট্যাপ করলে প্যানেল খুলে (ব্রাইটনেস +/-, Quick Settings, Notification, Display/Settings শর্টকাট)।
- অ্যাপের ভেতরেও একই কন্ট্রোল আছে।
- Root দিয়ে সিস্টেম কমান্ড চালায়:
  - ব্রাইটনেস কন্ট্রোল (`settings put system screen_brightness`)
  - Quick Settings / Notification প্যানেল (`cmd statusbar expand-*`)
  - অটো-রোটেশন টগল

## ব্যবহার
1. APK ইনস্টল করুন।
2. অ্যাপ খুলে root permission Allow করুন।
3. "Overlay permission দিন" থেকে overlay অনুমতি দিন।
4. "চালু করুন" চাপলে floating bubble আসবে। এরপর অ্যাপ বন্ধ করলেও bubble থেকে কন্ট্রোল করা যাবে।

## APK
GitHub Actions থেকে debug APK বানানো হয়:
- Actions > Build APK > latest successful run > Artifacts > `touch-helper-debug-apk`

## নোট
- এটা ডিসপ্লের ভাঙা টাচ ঠিক করে না; শুধু কাজ চালানোর বিকল্প কন্ট্রোল দেয়।
- Root দরকার।
