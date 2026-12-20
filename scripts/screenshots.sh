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

shot 01-스토리1
tap "다음"; shot 02-스토리2
tap "다음"; shot 03-스토리3
tap "🚀 출동 시작"
shot 04-오늘놀이
tap "🔋 보통"; tap "30분"; tap "🏠 집"
up; shot 05-오늘놀이-추천
tap "놀이 카드"; shot 06-놀이카드
tap "잠자는 거인"; tap "♡ 찜하기"; shot 07-놀이카드-상세
up; tap "다 놀았어요! 일지에 남기기"; tap "😆 최고"; shot 08-일지쓰기
tap "저장하기"; shot 09-놀이일지
tap "출동 플랜"; tap "🚀 코스 짜기"; shot 10-출동플랜
up; up; up; up; shot 11-엄마출동요청
up; up; up; shot 11b-놀이모임초대장
tap "오늘 놀이"; shot 12-칭호
tap "설정"; shot 13-설정
