set -eu
adb install app/build/outputs/apk/debug/app-debug.apk
adb install app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell input keyevent 82
sleep 12
adb shell am instrument -w -e class com.example.ReviewScreens com.dotwellabs.anywidgets.test/androidx.test.runner.AndroidJUnitRunner | tee result.txt
mkdir -p screens
for name in 01-home 02-customize 03-library 04-builder 05-settings 06-create; do
    adb exec-out run-as com.dotwellabs.anywidgets cat files/$name.png > screens/$name.png
    file screens/$name.png | grep 'PNG image'
done
grep 'OK (1 test)' result.txt
