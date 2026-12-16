# AmneziaLegacy

Экспериментальный форк [AmneziaVPN 5.1.1.10](https://github.com/amnezia-vpn/amnezia-client/tree/5.1.1.10) для Android 8.0 и 8.1 на ARM64. Проект не связан с командой Amnezia. Код протоколов, включая AmneziaWG, взят из исходного релиза.

## Что проверено

На Samsung Galaxy A5 с Android 8.0 адаптированный APK открыл экран добавления подключения после повторного запуска. После исправления Android Keystore удалось импортировать профиль из файла .vpn. Android зарегистрировал VPN-интерфейс. Этот прототип собран из готового APK. Он использует отдельное хранилище AmneziaVPN-Legacy26. Профили из раннего прототипа автоматически не переносятся. Перед обновлением сохраните копию настроек. Сборка приложения из исходников этой ветки, Android 8.1 и работа туннелей ещё не проверены. Перед использованием проверьте подключение, DNS, маршрутизацию, восстановление после смены сети и отключение на тестовом сервере.

## Сборка

Ветка `android8` содержит изменения для API 26. [Android 8 ARM64](https://github.com/caruno-git/AmneziaLegacy/actions/workflows/legacy.yml) запускается при публикации изменений и вручную. Задание собирает клиент из исходников с готовыми библиотеками Qt 6.10.1 и сохраняет неподписанный APK. Закрытые настройки сервисов Amnezia не включены.

Для локальной сборки на Linux x86_64 нужны JDK 17, Android SDK 36, Build Tools 36.0.0, NDK 27.0.11718014, Python 3.12, CMake, Ninja и Go. Установите зависимости по шагу Install build dependencies в [workflow](.github/workflows/legacy.yml). Укажите ANDROID_HOME и RUNNER_TEMP. Используйте отдельную чистую копию Qt для каждой сборки, поскольку скрипт меняет QtCore и Qt6Android.jar на месте.

```bash
git submodule update --init
export QT_VERSION=6.10.1
export QT_ROOT_PATH="$RUNNER_TEMP/Qt/$QT_VERSION"
export ANDROID_NDK_ROOT="$ANDROID_HOME/ndk/27.0.11718014"
export ANDROID_PLATFORM=android-26 ANDROID_ABI=arm64-v8a APP_ANDROID_MIN_SDK=26
export LEGACY_ENTROPY_LIB="$RUNNER_TEMP/libentropy.so"
bash deploy/legacy/build.sh
```

Скрипт проверяет минимальную версию Android у файла `deploy/build/client/android-build/AmneziaVPN.apk`. Для Android 8 Qt получает случайные байты через системный вызов getrandom и обрабатывает экран как устройство без выреза. Для журналирования клиент определяет процесс через ActivityManager.

## Подпись и обновления

Идентификатор приложения остаётся `org.amnezia.vpn`. Официальная версия и форк имеют разные подписи. Перед сменой версии экспортируйте настройки, поскольку удаление приложения стирает его данные. Для обновления поверх прототипа нужен тот же закрытый ключ и код версии не ниже установленного.

Для владельца ключа предусмотрен [скрипт подписи](deploy/legacy/sign.ps1) под Windows. Он принимает пути к APK, каталогу с AmneziaLegacy.p12 и password.txt и новому выходному файлу. Скрипт проверяет отпечаток сертификата прототипа. Для собственных сборок используйте личный ключ и apksigner. Не публикуйте ключи и пароли.

## Обновление исходников

[Sync upstream dev](.github/workflows/sync.yml) запрашивает синхронизацию ветки dev каждый понедельник в 04:20 UTC. Для этого нужны работающие GitHub Actions. Изменения в android8 переносятся отдельно после проверки совместимости.

[Документация исходного проекта](README_UPSTREAM.md) · [Лицензия](LICENSE) · [Сторонние компоненты](THIRD_PARTY_LICENSES.md)
