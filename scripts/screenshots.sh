#!/bin/bash
# 에뮬레이터에서 앱을 열고 주요 화면을 찍어 shots/ 폴더에 저장
set -x
mkdir -p shots
PKG=kr.appachuldong.app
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
type_text() { adb shell input text "$1"; sleep 1; }

shot 01-스토리1
tap "건너뛰기"
tap "설정"; tap "아이 이름이나 애칭 (선택)"; type_text "Minjun"; adb shell input keyevent 4; sleep 1
tap "5세"; shot 02-아이정보
up; shot 02b-알림설정
adb shell input keyevent 4; sleep 2
shot 03-오늘놀이
tap "🌧️ 비 오는 날"; shot 04-상황별
tap "이불 동굴 탐험"; shot 05-놀이카드-상세
tap "▶ 지금 시작 (한 단계씩 보여 드려요)"; shot 06-놀이중-첫마디
tap "시작!"; shot 07-놀이중-단계
tap "다음 단계"; tap "다음 단계"; shot 08-놀이중-마지막
tap "다 놀았다! 🎉"; tap "😆 최고"; tap "저장하기"; shot 09-놀이일지-달력
tap "오늘 놀이"; shot 10-오늘놀이-복귀
tap "🔋 보통"; tap "30분"; tap "🏠 집"; sleep 2; shot 10b-오늘놀이-자동스크롤
tap "출동 플랜"; tap "🚀 코스 짜기"; shot 11-출동플랜
