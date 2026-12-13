# Sourced from .travis.yml before_install: selects the JDK for this leg and puts
# Maven 3.8.8 (last Maven line that still runs on JDK 7) on PATH.
if [ "$SEAL_JDK" = "7" ]; then
  SEAL_BASE_CACERTS="$(find -L "$JAVA_HOME" -name cacerts -type f | head -1)"
  mkdir -p /tmp/zulu-jdk
  curl -fsSL https://cdn.azul.com/zulu/bin/zulu7.56.0.11-ca-jdk7.0.352-linux_x64.tar.gz | tar xz --strip-components=1 -C /tmp/zulu-jdk
  # JDK 7's bundled truststore predates the CA chain Maven Central uses today.
  cp "$SEAL_BASE_CACERTS" /tmp/zulu-jdk/jre/lib/security/cacerts
  export JAVA_HOME=/tmp/zulu-jdk
  export MAVEN_OPTS="-Xmx1g -XX:MaxPermSize=512m -Dhttps.protocols=TLSv1.2"
fi
mkdir -p /tmp/seal-maven
curl -fsSL https://archive.apache.org/dist/maven/maven-3/3.8.8/binaries/apache-maven-3.8.8-bin.tar.gz | tar xz --strip-components=1 -C /tmp/seal-maven
export M2_HOME=/tmp/seal-maven
export PATH="$JAVA_HOME/bin:/tmp/seal-maven/bin:$PATH"
java -version
mvn -version
