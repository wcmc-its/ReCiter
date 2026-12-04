FROM amazoncorretto:21.0.13-alpine

RUN apk update && apk upgrade --no-cache

# Set workdir
WORKDIR /app

# Copy the application JAR file
ARG JAR_FILE=target/reciter-*.jar
COPY ${JAR_FILE} /app/app.jar

# Comment this if you do not have NewRelic integration
RUN wget https://download.newrelic.com/newrelic/java-agent/newrelic-agent/current/newrelic-java.zip && \
	unzip newrelic-java.zip -d /app    

EXPOSE 5000
CMD ["java", "-Djava.security.egd=file:/dev/./urandom", "-XX:+PrintFlagsFinal", "-jar", "/app/app.jar"]
