FROM gradle:9.9.4-jdk21

USER root

ENV CLI_URL="https://dl.google.com/android/repository/commandlinetools-linux-15859902_latest.zip" \
    ANDROID_HOME="/root/Android/Sdk" \
    ANDROID_SDK_ROOT="/root/Android/Sdk" \
    ANDROID_VERSION=37.1 \
    ANDROID_BUILD_TOOLS_VERSION=37.0.0

RUN mkdir -p "$ANDROID_HOME" .android \
    && cd "$ANDROID_HOME" \
    && curl -o cli.zip $CLI_URL \
    && unzip cli.zip \
    && rm cli.zip \
    && mv cmdline-tools latest \
    && mkdir cmdline-tools \
    && mv latest cmdline-tools

ENV PATH="$PATH:$ANDROID_HOME/cmdline-tools/latest/bin"

RUN yes | sdkmanager --licenses
RUN sdkmanager --update
RUN sdkmanager --install "build-tools;${ANDROID_BUILD_TOOLS_VERSION}"
RUN sdkmanager --install "platforms;android-${ANDROID_VERSION}"
RUN sdkmanager --install "platform-tools"
RUN sdkmanager --install "ndk;28.2.13676358"
RUN sdkmanager --install "ndk;30.0.16248370"

RUN apt update && apt install -y build-essential file apt-utils python3-requests

RUN curl "https://awscli.amazonaws.com/awscli-exe-linux-x86_64-2.44.3.zip" -o "/tmp/awscliv2.zip" \
        && (echo "e01caa764c28810d6384793e39c25a93fa98a6bb7c4acde01d835776b297aa55  /tmp/awscliv2.zip" | sha256sum -c -) \
        && unzip /tmp/awscliv2.zip -d /tmp \
        && /tmp/aws/install \
        && rm -rf /tmp/aws