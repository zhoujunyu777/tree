#!/bin/bash
export JAVA_HOME="C:/Users/zhou/.workbuddy/binaries/java/versions/21.0.9/jdk-21.0.12+8"
export M2_HOME="C:/Users/zhou/.workbuddy/binaries/apache-maven/apache-maven-3.9.9"
MAVEN_OPTS="-Xmx1024m"
exec "$JAVA_HOME/bin/java" $MAVEN_OPTS \
  -classpath "$M2_HOME/boot/plexus-classworlds-2.8.0.jar" \
  "-Dclassworlds.conf=$M2_HOME/bin/m2.conf" \
  "-Dmaven.home=$M2_HOME" \
  "-Dmaven.multiModuleProjectDirectory=$(pwd)" \
  org.codehaus.plexus.classworlds.launcher.Launcher "$@"
