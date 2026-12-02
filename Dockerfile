# Stage 1: Build the WAR file with Maven & JDK 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

# Remove any manually placed MySQL JAR so Maven bundles a single clean version
RUN rm -f src/main/webapp/WEB-INF/lib/mysql-connector-j-*.jar && mvn clean package -DskipTests

# Stage 2: Run on Apache Tomcat 10.1 (Jakarta EE 10)
FROM tomcat:10.1-jdk21
RUN rm -rf /usr/local/tomcat/webapps/*

# Deploy as ROOT.war so the site opens directly at /
COPY --from=build /app/target/*.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

# Bind Tomcat to Render's $PORT automatically (falls back to 8080 locally)
CMD sed -i "s/port=\"8080\"/port=\"${PORT:-8080}\"/" /usr/local/tomcat/conf/server.xml && exec catalina.sh run
