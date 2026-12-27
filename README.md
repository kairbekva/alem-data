# älem: Деректер (JSON/API, Room, Coroutines)

**Жауапты:** Қайырбек Дарина, ИС-24А, Астана Халықаралық Университеті

Іс-шара тізімін жүктеу, талдау және телефон жадында сақтау.

Бұл älem қосымшасының бір модулі, жеке жиналмайды. Толық жоба: https://github.com/berikkqw/alem

**Стек:** Room 2.6.1, Coroutines, Flow, HttpURLConnection, org.json

| Файл | Не істейді |
|---|---|
| `AfishaApp.kt` | Қосымша класы: база, Repository, фото кэші |
| `data/Repository.kt` | Желіден не ішкі файлдан жүктеп, Room-ға жазады |
| `data/EventJson.kt` | JSON талдау |
| `data/Models.kt` | Room кестелері: Event, Ticket, Note, Mark |
| `data/AppDb.kt` | DAO, база және миграция 1 → 2 |
| `data/Prefs.kt` | Баптауларды сақтау |
| `app/src/main/assets/events.json` | Ішкі үлгі тізім |
| `api-example.json` | API пішімінің үлгісі |
