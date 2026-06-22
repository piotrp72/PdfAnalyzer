# Program do zmiany nazw potwierdzeń przelewów do ZUS i US

## Input
Do katalogu na jaki wskazuje stała `PATH` należy wrzucić potwierdzenia przelewów z PKO BP w formacie `pdf`.

## Logika
Ponieważ potwierdzenie są zabezpieczone, wiec przed  przetwarzaniem z oryginalnego pliku usuwane są zabezpieczenia. 
Plik pdf jest dzielony na linie.
Program analizuje je wyszykując określonych ciągów znaków i na podstawie wyników określa czy chodzi o potwierdzenie ZUS, PPE czy VAT.
Program nie jest zoptymalizowany ale na domowe warunki wystarcza. 
 
## Output
Pliki o zmienionych nazwach zapisywane są w katalogu `PATH/result` (katolog należy wcześniej utworzyć).
Oryginalne pliki nie są ruszane. 