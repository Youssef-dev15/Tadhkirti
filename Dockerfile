FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY . .
RUN mvn -q -B clean package

FROM eclipse-temurin:17-jre
ARG SERVICE
ARG PAQUET
WORKDIR /app
COPY --from=build /src/${SERVICE}/target/${SERVICE}-1.0.jar app.jar
COPY --from=build /src/${SERVICE}/target/lib lib
ENV CLASSE=tn.billetterie.${PAQUET}.Main
CMD java -cp "app.jar:lib/*" $CLASSE
