-- Boş veritabanında şema kurulduktan sonra bir kez çalıştırılır.
-- Bu dosya ortak demo kayıtlarını da içerir.
begin;

insert into public.yurt (id, tur, ad, adres, kapasite)
values
    (1, 'YURT', 'Örnek Öğrenci Yurdu', 'Örnek Kampüs', 120),
    (2, 'YURT', 'Kuzey Öğrenci Yurdu', 'Kuzey Kampüs', 160);

insert into public.blok (id, yurt_id, ad, kat_sayisi)
values
    (1, 1, 'A Blok', 3),
    (2, 1, 'B Blok', 3),
    (3, 2, 'A Blok', 4),
    (4, 2, 'B Blok', 4);

insert into public.oda (id, blok_id, oda_no, kat, kapasite)
values
    (1, 1, '101', 1, 3),
    (2, 2, '201', 2, 3),
    (3, 3, '101', 1, 3),
    (4, 4, '201', 2, 3);

insert into public.camasirhane (id, blok_id, ad, kat, acilis_saati, kapanis_saati)
values
    (1, 1, 'A Blok Çamaşırhanesi', 0, '08:00', '22:00'),
    (2, 2, 'B Blok Çamaşırhanesi', 0, '08:00', '22:00'),
    (3, 3, 'Kuzey A Blok Çamaşırhanesi', 0, '08:00', '22:00'),
    (4, 4, 'Kuzey B Blok Çamaşırhanesi', 0, '08:00', '22:00');

insert into public.rol (id, ad)
values (1, 'OGRENCI'), (2, 'GOREVLI'), (3, 'YONETICI');

-- A, B, yönetici ve C mevcut demo parolalarını kullanır.
-- Tüm demo giriş bilgileri arayuz/api/oturum.md dosyasındadır.
insert into public.kullanici (id, rol_id, oda_id, camasirhane_id, yurt_id, ad, soyad, eposta, sifre_hash)
values
    (101, 1, 1, null, null, 'Öğrenci', 'A', 'ogrenci.a@example.com',
     '4dafb123f4d95a2008525ea2bf8686c63f7a652de40d3aa0a5c806c3c49de7070da3d69d64d9e6807c1f1a8ea28ef67a'),
    (102, 1, 1, null, null, 'Öğrenci', 'B', 'ogrenci.b@example.com',
     'b576d699c6150d95ae72d32430050584a0a5701c04c518fbba74436252de16b659aae8d0f4341cbcca0370b0d01917fa'),
    (103, 3, null, null, 1, 'Demo', 'Yönetici', 'yonetici@example.com',
     '47b939ed78acfd688fb7aa701751c2e012d20d751b5ee3b8ffaa0f3c7e0ffa20e20d2dbd0839b221eb600f8ec7acc9d7'),
    (104, 1, 1, null, null, 'Öğrenci', 'C', 'ogrenci.c@example.com',
     'ce95632f57abcf5fd10412efdedf812ad1f5255674fcb623df898f1ed9dc9b2b4eb4ad61757ccf56a2108fd68ffb44f6'),
    (105, 2, null, 1, null, 'Demo', 'Görevli', 'gorevli@example.com',
     '39219a5c4d882dcb775e366485fba3c92053f161288180acef245cd3b80d05fa7bf094ccf82344e50a458535930cd344'),
    (106, 1, 2, null, null, 'Öğrenci', 'D', 'ogrenci.d@example.com',
     'af0abe2a91fec8a088ab2dee4b32ac248bfa3d25f3a6ba124c1b9a64a461dfa053680c134865f003ab00613d2954d45d'),
    (107, 1, 3, null, null, 'Öğrenci', 'E', 'ogrenci.e@example.com',
     'bdaaf32d958095121f075b60e33d470dd78bc106e55e3510a877b43a109aa5ff6b4c47db64cd0bc12fe6178eeb40b332'),
    (108, 1, 4, null, null, 'Öğrenci', 'F', 'ogrenci.f@example.com',
     'f2dd44d375c2b247a0c227af1455126a3220fac089379774a77f6a392e32f01b904bcd1ff9c750edaa30d245ea4bde49');

insert into public.makine_turu (id, ad, kapasite_kg, varsayilan_sure_dk, slot_suresi_dk)
values (1, 'CAMASIR', 8, 45, 60), (2, 'KURUTMA', 8, 40, 60);

insert into public.makine (id, camasirhane_id, makine_turu_id, kod)
values
    (1, 1, 1, 'CM-01'),
    (2, 1, 2, 'KM-01'),
    (3, 1, 1, 'CM-02'),
    (4, 1, 2, 'KM-02'),
    (5, 2, 1, 'CM-03'),
    (6, 2, 2, 'KM-03'),
    (7, 2, 1, 'CM-04'),
    (8, 2, 2, 'KM-04'),
    (9, 3, 1, 'CM-05'),
    (10, 3, 2, 'KM-05'),
    (11, 3, 1, 'CM-06'),
    (12, 3, 2, 'KM-06'),
    (13, 4, 1, 'CM-07'),
    (14, 4, 2, 'KM-07'),
    (15, 4, 1, 'CM-08'),
    (16, 4, 2, 'KM-08');

with demo_gunu as (
    select (current_timestamp at time zone 'Europe/Istanbul')::date + 1 as tarih
)
insert into public.slot (id, makine_id, baslangic, bitis)
select 1001, 1,
       (tarih + time '10:00') at time zone 'Europe/Istanbul',
       (tarih + time '11:00') at time zone 'Europe/Istanbul'
from demo_gunu;

-- Diğer slotların otomatik kimlikleri 1001'den sonra başlar.
alter table public.slot alter column id restart with 1002;

with demo_gunu as (
    select (current_timestamp at time zone 'Europe/Istanbul')::date as bugun
)
insert into public.slot (makine_id, baslangic, bitis)
select m.id,
       saat.baslangic at time zone 'Europe/Istanbul',
       (saat.baslangic + interval '60 minutes') at time zone 'Europe/Istanbul'
from public.makine m
join public.camasirhane c on c.id = m.camasirhane_id
cross join demo_gunu
cross join (values (0), (1)) gun(kaydirma)
cross join lateral generate_series(
    demo_gunu.bugun + gun.kaydirma + c.acilis_saati,
    demo_gunu.bugun + gun.kaydirma + c.kapanis_saati - interval '60 minutes',
    interval '60 minutes'
) saat(baslangic)
where not (m.id = 1 and gun.kaydirma = 1 and saat.baslangic::time = time '10:00')
order by m.id, saat.baslangic;

-- Her çamaşırhanede aynı bloktan bir öğrenciye yarının ilk saatini ayır.
-- Makine 1'i üç telefonlu provada kullanılacak 1001 senaryosuna hazır bırak.
with demo_gunu as (
    select (current_timestamp at time zone 'Europe/Istanbul')::date + 1 as yarin
)
insert into public.rezervasyon (slot_id, kullanici_id, durum)
select s.id, demo.kullanici_id, 'AKTIF'
from (values (3, 104), (5, 106), (9, 107), (13, 108)) demo(makine_id, kullanici_id)
join public.makine m on m.id = demo.makine_id
join public.camasirhane c on c.id = m.camasirhane_id
cross join demo_gunu
join public.slot s on s.makine_id = m.id
    and s.baslangic = ((demo_gunu.yarin + c.acilis_saati) at time zone 'Europe/Istanbul')
order by m.id;

insert into public.ceza_turu (ad)
values ('Manuel Ceza');

insert into public.bildirim_turu (kod, ad)
values ('SIRA_GELDI', 'Sıra Geldi');

-- Bir sonraki üretilen kimlik, sabit demo kimliklerinden sonra gelir.
alter table public.yurt alter column id restart with 3;
alter table public.blok alter column id restart with 5;
alter table public.oda alter column id restart with 5;
alter table public.camasirhane alter column id restart with 5;
alter table public.kullanici alter column id restart with 109;
alter table public.makine_turu alter column id restart with 3;
alter table public.makine alter column id restart with 17;

commit;
