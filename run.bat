@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

echo ==========================================
echo   تشغيل وبناء تطبيق نمو بلس (Nomo Plus)
echo ==========================================

if not exist "gradle\wrapper\gradle-wrapper.jar" (
    echo [خطأ] ملف gradle\wrapper\gradle-wrapper.jar غير موجود.
    pause
    exit /b 1
)

if exist "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.8-hotspot\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-25.0.5.8-hotspot"
    set "PATH=%JAVA_HOME%\bin;%PATH%"
)

echo [1/3] جارٍ بناء ملف APK للتطبيق...
java -Xmx64m -Xms64m "-Dorg.gradle.appname=gradlew" -cp "gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain assembleDebug
if errorlevel 1 (
    echo [خطأ] فشل بناء التطبيق. راجع الأخطاء أعلاه.
    pause
    exit /b 1
)

set "APK_PATH=app\build\outputs\apk\debug\app-debug.apk"
if not exist "%APK_PATH%" (
    echo [خطأ] لم يتم العثور على ملف APK في %APK_PATH%
    pause
    exit /b 1
)

echo [2/3] تم بناء ملف التطبيق بنجاح:
echo %CD%\%APK_PATH%

set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if not exist "%ADB%" (
    echo [ملاحظة] أداة ADB غير موجودة. يمكنك تثبيت ملف APK يدوياً على هاتفك.
    pause
    exit /b 0
)

echo [3/3] التحقق من وجود هاتف أو محاكي متصل...
"%ADB%" get-state >nul 2>&1
if errorlevel 1 (
    echo [ملاحظة] لا يوجد جهاز أندرويد أو محاكي متصل حالياً.
    echo يمكنك نقل وتثبيت الملف التالي على هاتفك مباشرة:
    echo %CD%\%APK_PATH%
    pause
    exit /b 0
)

echo جارٍ تثبيت التطبيق وتشغيله على الجهاز المتصل...
"%ADB%" install -r "%APK_PATH%"
if errorlevel 1 (
    echo [خطأ] تعذر تثبيت التطبيق على الجهاز.
    pause
    exit /b 1
)

"%ADB%" shell am start -n com.aistudio.socialgrowth.nmbxqz/com.example.MainActivity
echo تم تشغيل تطبيق نمو بلس بنجاح!
pause
