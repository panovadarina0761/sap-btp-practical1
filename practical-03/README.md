# Практична робота №3 — мультитенантний SaaS-застосунок у SAP BTP

**Дисципліна:** Хмарні та Грід-технології
**Студентка:** Панова Д., група ТВ-61мп

Методичні вказівки: [practical-03/README.md](https://github.com/yuray76/cloud-grid-technologies-2026/blob/main/practical-03/README.md),
приклад: [saasDemo](https://github.com/yuray76/saasDemo).

> **Примітка.** SAP BTP Trial станом на грудень 2026 року тимчасово вимкнений з боку SAP,
> тому субакаунти Provider і Consumer створити неможливо. За погодженням з викладачем здається
> готовий до деплою SaaS-проєкт: застосунок Hello World з практичної роботи №1, перетворений
> на мультитенантний, з успішною локальною MTA-збіркою (`mbt build`).

## Структура

```
practical-03/
├── mta.yaml                        # MTA: approuter, saas-registry, xsuaa (shared), html5-repo, destinations
├── package.json, ui5.yaml, ui5-deploy.yaml, xs-app.json
├── webapp/                         # Hello World App (sap.cloud.service = kpi_helloworld)
├── helloworldsaas-approuter/       # мультитенантний App Router
│   ├── package.json
│   └── xs-app.json
├── workzone/cdm.json               # каталог, група і роль для SAP Build Work Zone
└── build-output.txt                # лог успішної збірки mbt build
```

## Частина 1. Hello World як SaaS у субакаунті Provider (10 балів)

Що змінено порівняно з практичною №1:

| Компонент | Налаштування |
|---|---|
| XSUAA | `tenant-mode: shared`, scope `$XSAPPNAME.Callback` для `sap-provisioning` |
| SaaS Registry | `saas-registry` (plan `application`), callbacks `onSubscription` і `getDependencies` на App Router |
| App Router | `TENANT_HOST_PATTERN: ^(.*)-${appname}.${default-domain}`, маршрути для provider і consumer |
| HTML5 Repository | `app-host` для завантаження застосунку, `app-runtime` для CDM-контенту |
| Destinations | `provider_cdm` (CDM-контент для Work Zone), `provider-rt` (runtime-доступ consumer) |
| manifest.json | `sap.cloud.service = kpi_helloworld`, inbound `helloworld-display` |

Перед деплоєм у `mta.yaml` замінюються параметри:

```yaml
parameters:
  subdomain: provider-subdomain        # subdomain субакаунта Provider
  customer_subdomain: consumer1-subdomain  # subdomain субакаунта Consumer 1
```

Збірка і деплой (у субакаунті Provider):

```bash
cd practical-03
npm install -g mbt
mbt build -p cf
cf login
cf deploy mta_archives/helloworldsaas_1.0.0.mtar
```

Результат локальної збірки — [`build-output.txt`](build-output.txt): архів
`helloworldsaas_1.0.0.mtar` згенеровано, у ньому App Router, застосунок `helloworldsaas.zip` і `cdm.json`.

## Частина 2. Consumer-субакаунт і підписка (4 бали)

1. У глобальному акаунті створити субакаунт **Consumer 1**.
2. Consumer 1 → Service Marketplace → **Hello World (Panova D.)** (категорія *Custom KPI Apps*) → Create subscription.
3. Перевірити: Instances and Subscriptions → статус **Subscribed**, посилання *Go to Application* відкриває
   `https://<consumer-subdomain>-helloworldsaas.cfapps.us10-001.hana.ondemand.com`.

## Частина 3. Плитка в SAP Build Work Zone у Consumer (6 балів)

1. Provider → Destinations: експортувати `provider_cdm` і `provider-rt`.
2. Consumer 1 → Destinations: імпортувати обидва; у `provider_cdm` вказати `Client ID`, `Client Secret`, `xsappname`
   із сервісного ключа `helloworldsaas-app-rt-key` (Provider, сервіс `helloworldsaas-app-rt-service`).
3. Consumer 1 → Entitlements + підписка на **SAP Build Work Zone, standard edition**; користувачу — `Launchpad_Admin`.
4. Work Zone → **Channel Manager** → New → Content Provider з destinations `provider_cdm` / `provider-rt`.
5. **Site Directory** → створити сайт → Site Settings → увімкнути роль *Hello World user* → Save.
6. Користувачу надати role collection `~provider_wz_helloworld_role`.
7. На сайті з'являється плитка **Hello World App**, яка відкриває застосунок, фізично розгорнутий у Provider.
