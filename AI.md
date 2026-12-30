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
8. Переписав `Main` з нуля, додавши всі обов'язкові сценарії: конструктор і фабрика, нормалізація, три порушення правил, некоректний сеттер, порівняння об'єктів, обчислювані методи, вивід усіх сутностей, закоментований рядок з поясненням.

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