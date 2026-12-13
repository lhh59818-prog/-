#!/bin/bash
# 에뮬레이터에서 앱을 열고 주요 화면을 찍어 shots/ 폴더에 저장
set -x
mkdir -p shots
PKG=kr.appachuldong.app
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n $PKG/.MainActivity
sleep 8
shot() { adb exec-out screencap -p > "shots/$1.png"; }
tap() {
  adb shell uiautomator dump /sdcard/u.xml > /dev/null
  adb pull /sdcard/u.xml /tmp/u.xml > /dev/null
  pos=$(python3 scripts/tap.py /tmp/u.xml "$1") || { echo "못 찾음: $1"; return 0; }
  adb shell input tap $pos
  sleep 2
}
up() { adb shell input swipe 540 1700 540 700 400; sleep 2; }
back() { adb shell input keyevent 4; sleep 2; }

shot 01-오늘놀이
tap "🔋 보통"; tap "30분"; tap "🏠 집"
shot 02-오늘놀이-추천
up; shot 03-이번주미션
tap "놀이 카드"; shot 04-놀이카드
tap "잠자는 거인"; shot 05-놀이카드-상세
up; tap "다 놀았어요! 일지에 남기기"; tap "😆 최고"; shot 06-일지쓰기
tap "저장하기"; shot 07-놀이일지
tap "출동 플랜"; tap "🚀 코스 짜기"; shot 08-출동플랜
up; shot 09-출동플랜-아래
tap "설정"; shot 10-설정
