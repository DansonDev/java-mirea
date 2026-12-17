#!/bin/zsh
cd -- "${0:A:h}" || exit 1
printf 'Практическая работа 6 — выбор маршрута согласования\nНажмите Enter для запуска...'
read -r
javac -encoding UTF-8 -d out src/ru/edu/pr03/*.java &&
  java -cp out ru.edu.pr03.SelfCheck --interactive
printf '\nПрограмма завершена. Нажмите Enter, чтобы закрыть...'
read -r
