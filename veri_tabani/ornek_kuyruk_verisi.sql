-- Yalnız C hesabını içermeyen eski demo verilerine öğrenci C'yi ekler.
-- Birleşik ornek_veri.sql dosyası C'yi içerir. Giriş bilgileri arayuz/api/oturum.md dosyasındadır.
begin;

-- Rol ve oda, öğrenci B (102) ile aynıdır.
with eklenen as (
    insert into public.kullanici (id, rol_id, oda_id, ad, soyad, eposta, sifre_hash)
    select 104, rol_id, oda_id, 'Öğrenci', 'C', 'ogrenci.c@example.com',
        'ce95632f57abcf5fd10412efdedf812ad1f5255674fcb623df898f1ed9dc9b2b4eb4ad61757ccf56a2108fd68ffb44f6'
    from public.kullanici
    where id = 102
    on conflict (id) do nothing
    returning id
), sayac as (
    select pg_get_serial_sequence('public.kullanici', 'id')::regclass as ad
)
-- Yalnız C eklenirse sayacı güncelle. Daha önce verilmiş kimliklerin gerisine dönme.
select setval(sayac.ad, greatest(
    eklenen.id,
    (select max(id) from public.kullanici),
    pg_sequence_last_value(sayac.ad)
))
from eklenen cross join sayac;

commit;
