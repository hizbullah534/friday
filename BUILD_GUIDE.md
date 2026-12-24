# FRIDAY — পুরো বিল্ড গাইড (মোবাইল Termux-এ)

এই ফোল্ডারটাই FRIDAY-এর সম্পূর্ণ সোর্স প্রজেক্ট। নিচের ধাপগুলো
Termux-এ কপি-পেস্ট করে চালান। PC লাগবে না।

## ধাপ ১ — এই ফাইলটি মোবাইলে আনুন

আমি দিচ্ছি `FRIDAY.zip`। আপনার `Downloads`-এ নামান, তারপর Termux-এ:

```
mkdir -p ~/FRIDAY
unzip ~/Downloads/FRIDAY.zip -d ~/FRIDAY
cd ~/FRIDAY
```

## ধাপ ২ — প্রজেক্ট দেখান

```
ls -R
```

## ধাপ ৩ — GitHub রিপোজিটরি তৈরি (ব্রাউজারে)

1. ব্রাউজারে github.com → আপনার অ্যাকাউন্ট → **New repository**
2. নাম: `friday-apk` (Private রাখলে ভালো)
3. Create repository

## ধাপ ৪ — কোড GitHub-এ push (Termux-এ)

```
git init
git add .
git commit -m "FRIDAY AI assistant"
git branch -M main
git remote add origin https://github.com/<আপনার-ইউজারনেম>/friday-apk.git
git push -u origin main
```

`<আপনার-ইউজারনেম>`-এ আপনার আসল নাম দিন।

Push করার সময় GitHub টোকেন চাইবে — সেটা
`~/.friday_token`-এ সেভ করা যেটার `ghp_` দিয়ে শুরু।
কমান্ড এটাই:

```
git push -u origin main
```
(উপরে `origin` URL-এ টোকেন এমবেড করা থাকলে সহজে হবে। না হলে:
`https://<টোকেন>@github.com/আপনার-ইউজারনেম/friday-apk.git` দিয়ে remote set করুন।)

## ধাপ ৫ — GitHub Actions দিয়ে APK বিল্ড (ক্লাউডে, ফ্রি)

1. github.com → আপনার `friday-apk` রিপোজিটরি
2. **Actions** ট্যাপ → **Build FRIDAY APK** → **Run workflow**
3. ৫–১০ মিনিট অপেক্ষা
4. **Artifacts** → `FRIDAY-debug.apk` ডাউনলোড

## ধাপ ৬ — ফোনে ইনস্টল

```
am install-unknown- sources ~/Downloads/FRIDAY-debug.apk
```
অথবা ফাইল ম্যানেজার থেকে APK-তে ট্যাপ করে ইনস্টল।

## ধাপ ৭ — FRIDAY চালু ও কনফিগার

1. FRIDAY অ্যাপ খুলুন
2. "API Key ও Settings সেট করুন" → আপনার Google AI Studio key পেস্ট → Save
3. সাশুবা (microphone) permission দিন
4. Settings → Accessibility → FRIDAY চালু করুন (UI automation-এর জন্য)
5. Settings → Notifications → FRIDAY notification access চালু করুন
6. "Friday" বলুন — FRIDAY সক্রিয় হবে

## সমস্যা হলে

```
# GitHub build log দেখতে:
# github.com/আপনার-ইউজারনেম/friday-apk/actions → সর্বশেষ run-এর log

# APK-এ সমস্যা:
adb logcat -d > /sdcard/friday_log.txt
```

## সিকিউরিটি নোট

- GitHub টোকেন (`~/.friday_token`) আরও টাচ করে রাখুন — কেউ পেল
  GitHub-এ পুশ করতে পারবে।
- Gemini API key ফোনের App-এর private store-এ থাকে, কোডে নেই।
- FRIDAY কখনো AI-generated শেল কমান্ড স্বয়ংক্রিয়ভাবে চালায় না।
- কখনো চোখে-দেখে রেকর্ড বা স্ক্রিন ক্যাপচার করে না — প্রতিবার
  permission দরকার।
