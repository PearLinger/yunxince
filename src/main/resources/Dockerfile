FROM adoptopenjdk/openjdk8
VOLUME /tmp
ADD *.jar api.jar
RUN /bin/cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && echo 'Asia/Shanghai' >/etc/timezone
EXPOSE 80
ENTRYPOINT ["java","-jar","/api.jar"]