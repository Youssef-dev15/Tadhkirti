@echo off
chcp 65001 >nul
call mvn -q clean package || (echo ECHEC DE COMPILATION & pause & exit /b 1)
start "broker" cmd /k java -cp "broker\target\broker-1.0.jar;broker\target\lib\*" tn.billetterie.broker.Main
timeout /t 3 >nul
start "client-service" cmd /k java -cp "client-service\target\client-service-1.0.jar;client-service\target\lib\*" tn.billetterie.client.Main
timeout /t 3 >nul
start "place-service" cmd /k java -cp "place-service\target\place-service-1.0.jar;place-service\target\lib\*" tn.billetterie.place.Main
timeout /t 3 >nul
start "paiement-service" cmd /k java -cp "paiement-service\target\paiement-service-1.0.jar;paiement-service\target\lib\*" tn.billetterie.paiement.Main
timeout /t 3 >nul
start "facturation-service" cmd /k java -cp "facturation-service\target\facturation-service-1.0.jar;facturation-service\target\lib\*" tn.billetterie.facturation.Main
timeout /t 3 >nul
start "evenement-service" cmd /k java -cp "evenement-service\target\evenement-service-1.0.jar;evenement-service\target\lib\*" tn.billetterie.evenement.Main
timeout /t 3 >nul
start "reservation-service" cmd /k java -cp "reservation-service\target\reservation-service-1.0.jar;reservation-service\target\lib\*" tn.billetterie.reservation.Main
timeout /t 3 >nul
start "notification-service" cmd /k java -cp "notification-service\target\notification-service-1.0.jar;notification-service\target\lib\*" tn.billetterie.notification.Main
timeout /t 3 >nul
