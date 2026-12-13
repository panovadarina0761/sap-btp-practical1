# Практична робота №2 — SAP Integration Suite

**Дисципліна:** Хмарні та Грід-технології
**Студентка:** Панова Д., група ТВ-61мп

Методичні вказівки: [practical-02/README.md](https://github.com/yuray76/cloud-grid-technologies-2026/blob/main/practical-02/README.md)

> **Примітка.** SAP BTP Trial (а отже, і SAP Integration Suite Trial) станом на грудень 2026 року
> тимчасово вимкнений з боку SAP. За погодженням з викладачем здається реалізація, яку можна
> перевірити без BTP: Groovy-скрипт частини 3 з локальними тестами, тіло запиту частини 2
> та точні налаштування iFlow для всіх частин, готові до відтворення, щойно BTP стане доступним.

## Структура

```
practical-02/
├── part2-notifications/
│   └── request-body.json          # тіло POST-запиту для iFlow сповіщень (частини 2 і 4)
└── part3-format/
    ├── FormatResponse.groovy      # скрипт формування відповіді JSON/XML (частина 3)
    └── test/
        ├── RunTests.groovy        # локальні тести скрипту
        ├── com/.../Message.groovy # заглушка класу Message з SAP CPI
        ├── odata-response.xml     # приклад відповіді OData ESPM (тестові дані)
        ├── request-json.json      # вхідне повідомлення з format = json
        ├── request-xml.json       # вхідне повідомлення з format = xml
        └── test-output.txt        # результат запуску тестів (5/5)
```

## Частина 1. Базовий Integration Flow

Реалізується за туторіалом SAP
[Design and Deploy Your First Integration Flow](https://developers.sap.com/tutorials/cp-starter-integration-cpi-design-iflow.html):

| Крок | Налаштування |
|---|---|
| Sender | HTTPS, Address `/CloudIntegrationTrial`, CSRF Protected вимкнено |
| JSON to XML Converter | перетворення вхідного JSON у XML |
| Content Modifier | Header `productIdentifier`, XPath `//productIdentifier`, `java.lang.String` |
| Request Reply → Receiver | OData V2, `https://espmrefapps.hana.ondemand.com/espm-cloud-web/espm.svc`, Entity `Products`, фільтр `Product ID eq ${header.productIdentifier}` |

Вхідне повідомлення:

```json
{ "productIdentifier": "HT-2000" }
```

## Частина 2. Push-сповіщення в SAP Build Work Zone

Реалізується за інструкцією
[kpiCPI/README.md](https://github.com/yuray76/btp-helloworld-app/blob/main/kpiCPI/README.md):

1. Work Zone → Settings → Notifications: увімкнути, згенерувати облікові дані.
2. BTP: Destination `SAP_Notifications` (OAuth2ClientCredentials), Destination Service instance + service key,
   роль `MessagingSend` у role collection `trial-content-support`.
3. Integration Suite: User Credentials `dest` (clientid / clientsecret із service key),
   пакет → Upload `notif.zip` → Configure: `region`, `subdomain`, `symanticObject` → Deploy.
4. POST на endpoint iFlow (Basic Auth) з тілом [`part2-notifications/request-body.json`](part2-notifications/request-body.json).
   Поле `verificationCode` заповнюється кодом від викладача.

## Частина 3. Відповідь у форматі JSON або XML

Зміни в iFlow з частини 1:

1. Вхідне повідомлення отримує параметр `format`:
   ```json
   { "productIdentifier": "HT-2000", "format": "json" }
   ```
2. У Content Modifier додається ще один header:

   | Name | Source Type | Source Value | Data Type |
   |---|---|---|---|
   | `format` | XPath | `//format` | `java.lang.String` |

3. Після Request Reply додається крок **Script → Groovy Script** з файлом
   [`FormatResponse.groovy`](part3-format/FormatResponse.groovy).

Логіка скрипту:

- `format = json` (без урахування регістру) — XML-відповідь OData перетворюється на JSON,
  повертається у форматованому вигляді, `Content-Type: application/json`;
- будь-яке інше значення або відсутній параметр — XML у форматованому вигляді, `Content-Type: application/xml`.

### Локальна перевірка

Потрібні Java 11+ і Groovy 4:

```bash
cd practical-02/part3-format/test
groovy -cp . RunTests.groovy
```

Результат — [`test-output.txt`](part3-format/test/test-output.txt): **5/5 тестів пройдено**
(`json`, `JSON`, `xml`, `csv`, без параметра).

## Частина 4. Автоматичний запуск за розкладом

Копія iFlow з частини 2 (Actions → Copy), у якій:

1. Start Message (HTTPS Sender) замінюється на **Timer Start Event**:

   | Параметр | Значення |
   |---|---|
   | Schedule | Recur Daily |
   | On Time | 09:00 |
   | Time Zone | (UTC+02:00) Europe/Kiev |

2. Одразу після Timer додається **Content Modifier**, який задає тіло повідомлення
   (вхідного HTTP-запиту більше немає):
   - Message Body → Type: Expression, вміст — JSON із [`request-body.json`](part2-notifications/request-body.json);
   - Message Header `Content-Type` = `application/json`.
3. Решта кроків iFlow (отримання токенів, створення типу сповіщення, відправка) — без змін.
4. Deploy → щодня о 09:00 сповіщення автоматично з'являється у SAP Build Work Zone.
