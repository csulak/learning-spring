
Para ejecutar en una terminal multiples request al mismo tiempo a una url:

for i in {1..5}; do
curl http://localhost:8080/api/personas &
done


