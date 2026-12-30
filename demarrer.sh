#!/usr/bin/env bash
# Compile puis lance tous les services (Ctrl+C pour tout arrêter)
cd "$(dirname "$0")"
mvn -q clean package || exit 1
mkdir -p logs
trap 'kill $(jobs -p) 2>/dev/null' EXIT
java -cp "broker/target/broker-1.0.jar:broker/target/lib/*" tn.billetterie.broker.Main > logs/broker.log 2>&1 &
sleep 3
java -cp "client-service/target/client-service-1.0.jar:client-service/target/lib/*" tn.billetterie.client.Main > logs/client-service.log 2>&1 &
sleep 3
java -cp "place-service/target/place-service-1.0.jar:place-service/target/lib/*" tn.billetterie.place.Main > logs/place-service.log 2>&1 &
sleep 3
java -cp "paiement-service/target/paiement-service-1.0.jar:paiement-service/target/lib/*" tn.billetterie.paiement.Main > logs/paiement-service.log 2>&1 &
sleep 3
java -cp "facturation-service/target/facturation-service-1.0.jar:facturation-service/target/lib/*" tn.billetterie.facturation.Main > logs/facturation-service.log 2>&1 &
sleep 3
java -cp "evenement-service/target/evenement-service-1.0.jar:evenement-service/target/lib/*" tn.billetterie.evenement.Main > logs/evenement-service.log 2>&1 &
sleep 3
java -cp "reservation-service/target/reservation-service-1.0.jar:reservation-service/target/lib/*" tn.billetterie.reservation.Main > logs/reservation-service.log 2>&1 &
sleep 3
java -cp "notification-service/target/notification-service-1.0.jar:notification-service/target/lib/*" tn.billetterie.notification.Main > logs/notification-service.log 2>&1 &
sleep 3
echo "Services lancés. Journaux dans logs/"
wait
