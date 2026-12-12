# Touch Helper (Root)

স্ক্রিনের ওপরের অংশের টাচ কাজ না করলে ব্রাইটনেস/Quick Settings নিয়ন্ত্রণের জন্য ছোট Android অ্যাপ।

## কী করে
- ব্রাইটনেস বাড়ায়/কমায় (root দিয়ে `settings put system screen_brightness ...`)
- Quick Settings ও Notification প্যানেল খোলে (`cmd statusbar ...`)
- Display/Wi-Fi/Bluetooth/Settings পেজ খোলে
- অটো-রোটেশন অন/অফ করে

## নোট
- এই অ্যাপ **root** ব্যবহার করে। প্রথমবার `su` পারমিশন চাইলে Allow দিতে হবে।
- এটা ডিসপ্লের ভাঙা টাচ ঠিক করে না; শুধু কাজ চালানোর বিকল্প কন্ট্রোল দেয়।

## APK
GitHub Actions থেকে debug APK বানানো হয়:
- Actions > Build APK > latest run > Artifacts > `touch-helper-debug-apk`
