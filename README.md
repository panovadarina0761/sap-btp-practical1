# Практична робота №1 — SAPUI5 на SAP BTP

**Дисципліна:** Хмарні та Грід-технології
**Студентка:** Панова Д., група ТВ-61мп

Робота за місією SAP Discovery Center
[Set Up SAP BTP for Fiori/SAPUI5 and create a Hello World app](https://discovery-center.cloud.sap/missiondetail/3585/3628/).

Містить два SAPUI5-застосунки (freestyle), підготовлені для розміщення плитками в
SAP Build Work Zone, standard edition:

| Застосунок | Папка | Що робить |
|---|---|---|
| **Hello World App** | `hello-world/` | Вітання, поле для імені, кнопка «Say Hello» з повідомленням |
| **Suppliers App** | `suppliers/` | Таблиця постачальників з OData V2 сервісу Northwind, пошук за назвою, деталі по кліку |

> **Примітка.** Станом на грудень 2026 року SAP BTP Trial тимчасово недоступний
> («Our trial environment is temporarily offline»), тому за погодженням з викладачем
> застосунки здаються як вихідний код + локальний запуск. Конфігурація для деплою
> в BTP і Work Zone (`mta.yaml`, `xs-app.json`, `crossNavigation` у `manifest.json`)
> уже готова.

## Структура

```
sap-btp-practical1/
├── mta.yaml                 # MTA-проєкт для деплою в Cloud Foundry (HTML5 Repository + Work Zone)
├── hello-world/
│   ├── package.json, ui5.yaml, ui5-deploy.yaml, xs-app.json
│   └── webapp/              # index.html, manifest.json, Component.js, view/, controller/, i18n/
└── suppliers/
    ├── package.json, ui5.yaml (проксі на Northwind), ui5-deploy.yaml, xs-app.json
    └── webapp/
```

## Локальний запуск

Потрібен [Node.js](https://nodejs.org) LTS (20 або новіший).

```bash
cd hello-world
npm install
npm start          # відкриє http://localhost:8080/index.html
```

```bash
cd suppliers
npm install
npm start          # дані беруться з https://services.odata.org через локальний проксі
```

## Деплой у SAP BTP (коли доступний акаунт)

1. У BTP cockpit підписатися на **SAP Business Application Studio** і **SAP Build Work Zone, standard edition**
   (або запустити Booster з місії).
2. Зібрати і задеплоїти MTA:
   ```bash
   npm install -g mbt
   mbt build
   cf login
   cf deploy mta_archives/kpi-practical1_1.0.0.mtar
   ```
3. Перевірити: `cf html5-list -di kpi-practical1-destination-service -u`.

## Розміщення плиток у SAP Build Work Zone

1. Site Manager → **Channel Manager** → оновити `HTML5 Apps` (кнопка Refresh).
2. **Content Manager** → **Content Explorer** → `HTML5 Apps` → додати *Hello World App* і *Suppliers App*.
3. Створити **Group** (наприклад, *Practical 1*) і додати в неї обидва застосунки.
4. Призначити застосунки ролі **Everyone**.
5. **Site Directory** → створити сайт → відкрити його: на головній сторінці будуть дві плитки.

## Технічні деталі

- UI5 завантажується з CDN `https://ui5.sap.com`, тема `sap_horizon`, мінімальна версія 1.120.
- `sap.cloud.service = kpi.practical1` — спільний для обох застосунків, щоб Work Zone бачив їх як один контент-провайдер.
- Semantic objects для навігації з плиток: `HelloWorld-display`, `Suppliers-display`.
- У BTP запити Suppliers App до `/V2/...` йдуть через destination `northwind`
  (описаний у `mta.yaml`, маршрут у `suppliers/xs-app.json`).
