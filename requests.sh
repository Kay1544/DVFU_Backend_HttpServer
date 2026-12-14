#!/bin/bash

BASE="http://localhost:8080"

req() {
  curl -s -w "\nHTTP Status: %{http_code}\n" "$@"
  echo
}

echo "==========================================="
echo "1. ФИЛЬМЫ"
echo "==========================================="

echo "--- 1.1 Создание фильма (Успех, 201) ---"
req -X POST "$BASE/movies" -H "Content-Type: application/json" -d '{"title":"Inception","durationMinutes":148}'

echo "--- 1.2 Создание фильма (Ошибка валидации, 400) ---"
req -X POST "$BASE/movies" -H "Content-Type: application/json" -d '{"title":"","durationMinutes":120}'

echo "--- 1.3 Получение списка фильмов (Успех, 200) ---"
req "$BASE/movies"

echo "--- 1.4 Фильтрация по названию (Успех, 200) ---"
req "$BASE/movies?title=cep"

echo "--- 1.5 Изменение фильма (Успех, 200) ---"
req -X PUT "$BASE/movies/1" -H "Content-Type: application/json" -d '{"title":"Inception (2010)","durationMinutes":148}'

echo "--- 1.6.1 Создание временного фильма (Успех, 201) ---"
req -X POST "$BASE/movies" -H "Content-Type: application/json" -d '{"title":"Temp Movie","durationMinutes":90}'

echo "--- 1.6.2 Удаление фильма без сеансов (Успех, 204) ---"
req -X DELETE "$BASE/movies/2"

echo "==========================================="
echo "2. СЕАНСЫ"
echo "==========================================="

START=$(date -u -d "+2 hours" +"%Y-%m-%dT%H:%M:%SZ" 2>/dev/null || date -u -v+2H +"%Y-%m-%dT%H:%M:%SZ")
START_IMAX=$(date -u -d "+1 hour" +"%Y-%m-%dT%H:%M:%SZ" 2>/dev/null || date -u -v+1H +"%Y-%m-%dT%H:%M:%SZ")

echo "--- 2.1 Создание STANDARD сеанса (Успех, 201) ---"
req -X POST "$BASE/sessions" -H "Content-Type: application/json" -d "{\"movieId\":1,\"startTime\":\"$START\",\"hallType\":\"STANDARD\",\"price\":500.0}"

echo "--- 2.2 Создание IMAX сеанса (Успех, 201) ---"
req -X POST "$BASE/sessions" -H "Content-Type: application/json" -d "{\"movieId\":1,\"startTime\":\"$START_IMAX\",\"hallType\":\"IMAX\",\"price\":900.0}"

echo "--- 2.3 Создание сеанса для несуществующего фильма (404) ---"
req -X POST "$BASE/sessions" -H "Content-Type: application/json" -d "{\"movieId\":999,\"startTime\":\"$START\",\"hallType\":\"STANDARD\",\"price\":100}"

echo "--- 2.4 Фильтрация сеансов по типу IMAX (Успех, 200) ---"
req "$BASE/sessions?hallType=IMAX"

echo "--- 2.5 Фильтрация: только доступные (Успех, 200) ---"
req "$BASE/sessions?onlyAvailable=true"

echo "--- 2.6 Обновление сеанса (Успех, 200, soldTickets сохраняются) ---"
req -X PUT "$BASE/sessions/1" -H "Content-Type: application/json" -d '{"price":600.0}'

echo "--- 2.7 Обновление с отрицательной ценой (Ошибка, 400) ---"
req -X PUT "$BASE/sessions/1" -H "Content-Type: application/json" -d '{"price":-10.0}'

echo "--- 2.8 Обновление с датой в прошлом (Ошибка, 400) ---"
req -X PUT "$BASE/sessions/1" -H "Content-Type: application/json" -d '{"startTime":"2020-01-01T10:00:00Z"}'

echo "==========================================="
echo "3. БИЗНЕС-ЛОГИКА (Покупка билетов)"
echo "==========================================="

echo "--- 3.1 Покупка 3 билетов на STANDARD (Успех, 200) ---"
req -X POST "$BASE/sessions/1/buy" -H "Content-Type: application/json" -d '{"count":3}'

echo "--- 3.2 Покупка 100 билетов (Ошибка: нет мест, 409) ---"
req -X POST "$BASE/sessions/1/buy" -H "Content-Type: application/json" -d '{"count":100}'

echo "--- 3.3 Покупка на IMAX за 1 час до начала (Успех, 200) ---"
req -X POST "$BASE/sessions/2/buy" -H "Content-Type: application/json" -d '{"count":1}'

echo "--- 3.4 Покупка на IMAX за 5 мин до начала (Ошибка: правило 15 мин, 409) ---"
START_SOON=$(date -u -d "+5 minutes" +"%Y-%m-%dT%H:%M:%SZ" 2>/dev/null || date -u -v+5M +"%Y-%m-%dT%H:%M:%SZ")
req -X POST "$BASE/sessions" -H "Content-Type: application/json" -d "{\"movieId\":1,\"startTime\":\"$START_SOON\",\"hallType\":\"IMAX\",\"price\":500.0}" > /dev/null
req -X POST "$BASE/sessions/3/buy" -H "Content-Type: application/json" -d '{"count":1}'

echo "--- 3.5 Покупка 0 билетов (Ошибка, 400) ---"
req -X POST "$BASE/sessions/1/buy" -H "Content-Type: application/json" -d '{"count":0}'

echo "--- 3.6 Переполнение int (Ошибка, 400) ---"
req -X POST "$BASE/sessions/1/buy" -H "Content-Type: application/json" -d '{"count":4294967297}'

echo "==========================================="
echo "4. УДАЛЕНИЕ И ОШИБКИ"
echo "==========================================="

echo "--- 4.1 Удаление фильма с сеансами (Ошибка: конфликт, 409) ---"
req -X DELETE "$BASE/movies/1"

echo "--- 4.2 Удаление сеанса (Успех, 204) ---"
req -X DELETE "$BASE/sessions/3"

echo "--- 4.3 Удаление несуществующего сеанса (404) ---"
req -X DELETE "$BASE/sessions/999"

echo "--- 4.4 Неверный метод (405) ---"
req -X PATCH "$BASE/movies"

echo "--- 4.5 Невалидный JSON (Ошибка, 400) ---"
req -X POST "$BASE/movies" -H "Content-Type: application/json" -d '{"title": "Inception",'

echo "--- 4.6 price=\"oops\" (Ошибка, 400) ---"
req -X POST "$BASE/sessions" -H "Content-Type: application/json" -d "{\"movieId\":1,\"startTime\":\"$START\",\"hallType\":\"STANDARD\",\"price\":\"oops\"}"

echo "--- 4.7 Несуществующий hallType (Ошибка, 400) ---"
req -X POST "$BASE/sessions" -H "Content-Type: application/json" -d "{\"movieId\":1,\"startTime\":\"$START\",\"hallType\":\"VIP\",\"price\":500.0}"