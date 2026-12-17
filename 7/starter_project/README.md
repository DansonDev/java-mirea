# Практическая работа №7

Нехорошев Борис, ЭФБО-17-25.
Тема: корпоративный заказ оборудования.

## Запуск

Нужен JDK 21. Команды выполняются из папки starter_project:

~~~sh
bash run_selfcheck.sh
bash run_selfcheck.sh --interactive
bash run_selfcheck.sh data/sample.csv
~~~

На Windows: run_selfcheck.bat или run_selfcheck.bat --interactive.
Скрипты собирают классы во временный каталог и удаляют его после завершения.

В интерактивном режиме можно ввести:

~~~text
M01;Monitor;10000;2;Офис
K01;Keyboard;2000;1;Склад
show
remove K01
confirm
exit
~~~

Формат ввода `productId;name;price;quantity[;comment]`. В файле sample.csv за комментарием идёт ожидаемый результат. Для проверки варианта запустите `bash run_selfcheck.sh --variant`.

## Индивидуальный вариант 19

В OrderItem я добавил необязательное поле comment. Можно оставить его пустым или записать до 200 символов. Более длинная строка отклоняется до изменения заказа.

Метод OrderService.addCommentSummary проходит по копиям из order.getItems(). Он пропускает пустые комментарии и соединяет остальные точкой с запятой и пробелом. Если комментариев нет, возвращается пустая строка.

[Решения и проверки](../DECISIONS.md)
