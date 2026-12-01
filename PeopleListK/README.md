# PeopleListK

Простое Android-приложение на Kotlin, отображающее список людей с помощью `ListView` и `ArrayAdapter`.

## Демонстрация работы

| Начальный список | Выделение элемента #3 | Переключение на элемент #6 |
| :---: | :---: | :---: |
| ![Начальный список](screenshots/1_initial_list.png) | ![Выделение элемента #3](screenshots/2_item_selected.png) | ![Переключение на элемент #6](screenshots/3_selection_changed.png) |

| Прокрутка вниз | Возврат вверх (выделение сохранено) | Добавление элемента (#21) |
| :---: | :---: | :---: |
| ![Прокрутка вниз](screenshots/4_scrolled_down.png) | ![Возврат вверх](screenshots/5_scrolled_back.png) | ![Добавление элемента](screenshots/6_added_person.png) |

## Реализация

1. **Разметка активности** (`res/layout/activity_main.xml`): заголовок со счётчиком, поле ввода `EditText`, кнопка «Добавить», строка выбранного элемента и `ListView`.
2. **Разметка элемента списка** (`res/layout/item_person.xml`): порядковый номер и полное имя человека.
3. **Генерация коллекции** (`res/values/strings.xml`, `Person.kt`): массивы `first_names` и `last_names` в строковых ресурсах; при старте генерируется 20 случайных комбинаций имени и фамилии.
4. **Адаптер и выделение** (`PeopleAdapter.kt`): кастомный наследник `ArrayAdapter<Person>` с `ViewHolder` и хранением `selectedPosition`. В `getView(...)` явно выставляются цвета фона и текста для выделенного и обычных элементов, благодаря чему выделение сохраняется при прокрутке и переиспользовании `convertView`.
5. **Добавление и клик по элементу** (`MainActivity.kt`):
   * `MainActivity` реализует интерфейс `AdapterView.OnItemClickListener` (`onItemClick`), обновляет `selectedPosition` и вызывает `notifyDataSetChanged()`.
   * Кнопка «Добавить» добавляет введённого человека или случайного (если поле пустое) и уведомляет адаптер методом `notifyDataSetChanged()`.
