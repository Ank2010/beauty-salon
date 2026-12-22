Mockito-тесты для второй лабораторной (6 Java-файлов)

1. Распакуйте архив в корень проекта bs.
2. Добавятся только файлы src/test/java/com/example/beautysalon/service/*ServiceMockitoTest.java.
3. Никакие исходные классы, контроллеры, репозитории и тесты первой лабораторной не заменяются.
4. Запустите тесты через IntelliJ: правой кнопкой на пакете service в src/test -> Run Tests.
   Или из корня проекта: mvnw.cmd -Dtest=*ServiceMockitoTest test (если есть Maven Wrapper).

Тесты используют Mockito без Spring-контекста и без подключения к PostgreSQL.
Проверяются чтение списка, поиск существующего/отсутствующего объекта, создание и защита от дублирования ключа.
Это не интеграционные тесты: работу SQL, ENUM, HTTP и реальной базы они не подтверждают.

Основано на присланном bs (2).zip и последнем исправлении EmployeeService из beauty-salon-reviewed-patch.zip.
