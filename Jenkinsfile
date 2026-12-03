// LumiAlert KH — Jenkins CI pipeline
// Requirements on the Jenkins agent:
//   - JDK 17+ on PATH (Gradle toolchains auto-install JDK 21 for the backend)
//   - unzip available (the pipeline auto-installs the Android SDK into the workspace)
//   - Docker available (for the PostgreSQL 16 test container in the backend stage)

pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        ANDROID_HOME = "${WORKSPACE}/android-sdk-home"
    }

    stages {
        stage('Android App') {
            steps {
                sh '''#!/bin/bash
                    set -e
                    if [ ! -x "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" ]; then
                        echo "==> Installing Android SDK command-line tools..."
                        TMPD="$(mktemp -d)"
                        curl -fsSL -o "$TMPD/cmdline-tools.zip" https://dl.google.com/android/repository/commandlinetools-linux-16111833_latest.zip
                        mkdir -p "$TMPD/extract" "$ANDROID_HOME/cmdline-tools"
                        if command -v unzip > /dev/null 2>&1; then
                            unzip -q "$TMPD/cmdline-tools.zip" -d "$TMPD/extract"
                        elif command -v python3 > /dev/null 2>&1; then
                            python3 -m zipfile -e "$TMPD/cmdline-tools.zip" "$TMPD/extract"
                        else
                            ( cd "$TMPD/extract" && jar xf "$TMPD/cmdline-tools.zip" )
                        fi
                        mv "$TMPD/extract/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"
                        rm -rf "$TMPD"
                        chmod -R +x "$ANDROID_HOME/cmdline-tools/latest/bin"
                    fi
                    SDKM="$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager"
                    echo "==> Accepting Android SDK licenses..."
                    yes | "$SDKM" --sdk_root="$ANDROID_HOME" --licenses > /dev/null 2>&1 || true
                    echo "==> Installing SDK packages (platform 37)..."
                    "$SDKM" --sdk_root="$ANDROID_HOME" "platform-tools" "platforms;android-37" > /dev/null
                '''
                dir('LumiAlertKH') {
                    sh './gradlew assembleDebug test --no-daemon'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'LumiAlertKH/app/build/test-results/**/TEST-*.xml'
                    archiveArtifacts artifacts: 'LumiAlertKH/app/build/outputs/apk/debug/*.apk', allowEmptyArchive: true
                }
            }
        }

        stage('Spring Boot API') {
            steps {
                script {
                    // Use a real PostgreSQL container when Docker is available; otherwise
                    // tests fall back to the H2 in-memory DB defined in src/test/resources.
                    def hasDocker = sh(
                        script: 'command -v docker > /dev/null 2>&1 && docker info > /dev/null 2>&1',
                        returnStatus: true
                    ) == 0
                    if (hasDocker) {
                        echo 'Docker detected -> testing against PostgreSQL 16 container'
                        sh 'docker rm -f lumi-ci-pg 2>/dev/null || true'
                        sh 'docker run -d --name lumi-ci-pg -e POSTGRES_DB=lumidb -e POSTGRES_USER=ci_user -e POSTGRES_PASSWORD=ci_pass -p 55432:5432 postgres:16'
                        sh '''#!/bin/bash
                            for i in $(seq 1 60); do
                                if docker exec lumi-ci-pg pg_isready -U ci_user > /dev/null 2>&1; then
                                    echo "PostgreSQL is ready"
                                    exit 0
                                fi
                                sleep 2
                            done
                            echo "PostgreSQL did not become ready in time"
                            exit 1
                        '''
                        withEnv([
                            'SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:55432/lumidb',
                            'SPRING_DATASOURCE_USERNAME=ci_user',
                            'SPRING_DATASOURCE_PASSWORD=ci_pass',
                            'SPRING_JPA_HIBERNATE_DDL_AUTO=create-drop'
                        ]) {
                            dir('LumiBackendAPI') {
                                sh './gradlew build --no-daemon'
                            }
                        }
                    } else {
                        echo 'Docker NOT available -> tests will use the H2 in-memory database'
                        dir('LumiBackendAPI') {
                            sh './gradlew build --no-daemon'
                        }
                    }
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'LumiBackendAPI/build/test-results/**/TEST-*.xml'
                    archiveArtifacts artifacts: 'LumiBackendAPI/build/libs/*.jar', allowEmptyArchive: true
                    sh 'docker rm -f lumi-ci-pg 2>/dev/null || true'
                }
            }
        }
    }

    post {
        success {
            echo 'LumiAlert KH CI: SUCCESS (Android APK + Spring Boot jar built and tested)'
        }
        failure {
            echo 'LumiAlert KH CI: FAILED — check the stage log above'
        }
    }
}
