REM @author Moyling @ Sedona Projects
@echo off
@title SedonaProject Client Dat
@java -Dfile.encoding=UTF-8 -Djava.util.logging.manager=org.sedona.log.AppLogManager -Xms1g -Xmx2g -jar .\libs\L2ClientDat.jar -debug
@pause
