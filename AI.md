# Робота з AI

## ЛР1

## Якщо ви користувалися AI

**Інструменти й промпти** (ключові — дослівно):
- Промпт: "Реалізуй класи моделі (Patient, Doctor, Appointment, MedicalRecord) для домену 'Клініка' з успадкуванням від BaseEntity, package-private утилітами валідації та форматування, публічним фасадом ClinicUtils, статичними фабриками для Patient і Doctor, валідацією в конструкторах і сеттерах, equals/hashCode без createdAt"

**Що AI зробив неправильно або не так, як вимагає завдання, і як ви це помітили:**
1. AI створив `ValidationHelper` і `FormatHelper` як `public`, порушуючи вимогу інкапсуляції допоміжних класів.
2. AI включив `createdAt` у `equals` і `hashCode`, що суперечить умові (два об'єкти з однаковими даними, створені в різний час, мають бути рівними).
3. AI не додав виклик `super()` у конструктори нащадків `BaseEntity`.
4. AI згенерував неповний `Main` без демонстрації всіх 8 сценаріїв.

**Що виправили самостійно і чому:**
5. Обмежив модифікатори доступу `ValidationHelper` і `FormatHelper` до package-private, залишивши `ClinicUtils` як єдиний публічний вхід.
6. Видалив `createdAt` з `equals`/`hashCode` у всіх сутностях.
7. Додав `super()` у кожен конструктор моделі.
8. Переписав `Main` з нуля, додавши всі обов'язкові сценарії: конструктор і фабрика, нормалізація, три порушення правил, некоректний сеттер, порівняння об'єктів, обчислювані методи, вивід усіх сутностей

## ЛР2

# Робота з AI

## Якщо ви користувалися AI

**Інструменти й промпти (ключові — дослівно):**
"Перероби Patient, Doctor, MedicalRecord на Java record з компактним конструктором, створи enum Specialization (з полем consultationPrice) та AppointmentStatus, напиши два switch-вирази в ClinicUtils без default для enum"

**Що AI зробив неправильно або не так, як вимагає завдання, і як ви це помітили:**
1. AI залишив успадкування BaseEntity для всіх чотирьох сутностей, включаючи record-и. Помітив при компіляції: record не може успадковувати клас, тому BaseEntity довелося прибрати з Patient, Doctor та MedicalRecord.
2. AI переробив у record і Appointment, хоча поле status позначене ✎ як мінливе — за умовою класи зі змінним станом лишаються класами.
3. AI написав switch-інструкції зі старим `case ... break` і додав `default` у перший switch по enum, порушивши вимогу вичерпності.
4. AI лишив у ValidationHelper метод requireAllowed і списки SPECIALIZATIONS та STATUSES — після переходу на enum вони зайві.

**Що виправили самостійно і чому:**
5. Прибрав BaseEntity з record-ів, залишивши його лише в Appointment; відмову від createdAt у record обґрунтував тим, що для незмінних сутностей час створення не є частиною ідентичності.
6. Повернув Appointment до класу з `final setStatus(AppointmentStatus)`.
7. Переписав `nextStatus` і `discountRate` як switch-вирази зі стрілками; у `nextStatus` прибрав default і перелічив усі 4 константи, у `discountRate` залишив default лише для вікових діапазонів.
8. Видалив requireAllowed і списки з ValidationHelper, а в ClinicUtils замінив String-параметри на типізовані AppointmentStatus та Specialization.
9. Додав у Specialization власне поле consultationPrice, конструктор і геттер — бо за умовою щонайменше один enum має поле й конструктор.

## ЛР3

# Робота з AI

## Якщо ви користувалися AI

**Інструменти й промпти:**

Промпт: "Напиши CsvLoader з try-with-resources, multi-catch і SLF4J логуванням для парсингу Patient та Doctor. Зроби InvalidDataException checked винятком. Напиши 6 тестів JUnit 5"

**Що AI зробив неправильно:**
1. AI спробував перехоплювати загальний `Exception` замість точкового `multi-catch` (`IllegalArgumentException | DateTimeParseException`), через що втрачалась точність обробки помилок і затиралися типи першопричин.
2. AI не додав залежність `logback-classic` у `build.gradle`, через що SLF4J виводив би лише попередження про відсутній binding.
3. У логах AI використовував конкатенацію рядків (`"Loaded " + n + " records"`), замість плейсхолдерів SLF4J (`"Loaded {} records"`), що ламає ліниве обчислення логів.

**Що виправили самостійно:**
4. Реалізував точний `multi-catch` у `ClinicParsers`, щоб коректно формувати повідомлення `InvalidDataException` з `cause`.
5. Додав `logback-classic` у залежності та налаштував `logback.xml` для виводу INFO, WARN і ERROR у консоль.
6. Замінив конкатенацію на плейсхолдери `{}` у всіх викликах `log.info` та `log.warn`, щоб дотриматися best practices SLF4J.

## ЛР4

# Робота з AI

## Якщо ви користувалися AI

**Інструменти й промпти (ключові — дослівно):**

"Реалізуй GenericRepository<T>, IdentityExtractor<T>, DuplicateIdentityException та SearchBenchmark для порівняння Map і List на 100 000 об'єктів"

**Що AI зробив неправильно або не так, як вимагає завдання, і як ви це помітили:**
1. AI використав звичайний `HashMap` для зберігання елементів. Помітив при аналізі: `HashMap` не гарантує стабільний порядок ітерації, тому `findAll()` повертав би елементи у випадковому порядку.
2. AI зробив `DuplicateIdentityException` checked-винятком (успадкованим від `Exception`), плутаючи його з `InvalidDataException` з ЛР3.
3. У методі `findByIdentity` AI повертав `null` замість `Optional<T>`, а в `findAll()` повертав пряме посилання на внутрішню колекцію, що дозволяло зовнішньому коду її модифікувати.

**Що виправили самостійно і чому:**
4. Замінив `HashMap` на `LinkedHashMap`, щоб зберегти порядок вставки при виклику `findAll()`.
5. Переробив `DuplicateIdentityException` на unchecked (успадковує `IllegalStateException`), оскільки дублікат — це помилка контракту репозиторію, а не поганий вхідний файл.
6. Змінив `findByIdentity` на повернення `Optional<T>`, а `findAll()` переписав через `List.copyOf(items.values())` для створення захисної копії, щоб клієнтський код не міг випадково викликати `.clear()` на внутрішньому стані репозиторію.

## ЛР5

# Робота з AI

## Якщо ви користувалися AI

**Інструменти й промпти (ключові — дослівно):**

"Implement Lab 5 for my Java clinic project: add Comparable to Patient and MedicalRecord consistent with equals, extend GenericRepository with stream(), findAllSorted(Comparator) and findAllSortedByIdentity(SortOrder), create PatientRepository and MedicalRecordRepository using Stream API (filter, map, sorted, distinct, limit, findFirst, groupingBy, reduce/sum) with SLF4J logging, 13 JUnit 5 tests, and Main demonstration."

**Що AI зробив неправильно або не так, як вимагає завдання, і як ви це помітили:**
1. У `Patient.compareTo` AI залишив порівняння лише за `fullName`, тоді як `equals` у record враховує всі три компоненти. Через це два пацієнти з однаковим ім'ям давали `compareTo == 0`, але були нерівні за `equals` — порушення контракту. Помітив при написанні тесту `treeSetUsesComparator`.
2. У `MedicalRecord.compareTo` AI використав віднімання `(int) a.treatmentCost - b.treatmentCost`, що втрачає точність на дробових цінах (100.20 і 100.70 злипалися в 0). Помітив, коли тест `comparesFractions` провалився.
3. `findAllSorted` AI написав циклом `for` + `Collections.sort`, а `findAllSortedByIdentity` — через рядки `"asc"`/`"desc"` в `if-else`, що суперечить забороні циклів і вимозі enum.
4. У `Main` AI розпаковував `Optional` через `if (opt.isPresent()) { opt.get(); }`, а в тестах оголосив змінну як `Set<MedicalRecord>` і викликав `.first()`, якого в інтерфейсі `Set` немає — `compileTestJava` падала з `cannot find symbol`.

**Що виправили самостійно і чому:**
5. Переписав `NATURAL_ORDER` на ланцюжок `Comparator.comparing(...).thenComparing(...)` від identity-поля, щоб `compareTo` був узгоджений з `equals`, і замінив віднімання на `comparingDouble`/`comparingInt`.
6. Перевів сортування на стрім (`stream().sorted(comparator).toList()`) і ввів enum `SortOrder` з `switch`-виразом без рядків-кваліфікаторів.
7. Замінив `isPresent()+get()` на `ifPresent`, `map().orElse()` і повернув `Optional` з `findFirstByName`; виправив тип змінної на `TreeSet` і додав пояснення поведінки `TreeSet` у `README.md`.