-- ============================================================================
-- SEED SCRIPT FOR SCHEMA.SQL
-- Popola il database con tabelle di lookup, un ricco catalogo di componenti
-- per ciascuna tipologia e build di esempio complete.
-- ============================================================================

PRAGMA foreign_keys = ON;

-- ============================================================================
-- 1. TABELLE LOOKUP / DIZIONARIO
-- ============================================================================

INSERT OR IGNORE INTO component_type (name) VALUES
    ('CPU'),
    ('GPU'),
    ('RAM'),
    ('STORAGE'),
    ('MOTHERBOARD'),
    ('CASE'),
    ('POWER_SUPPLY'),
    ('COOLING'),
    ('PERIPHERAL');

INSERT OR IGNORE INTO socket (name) VALUES
    ('AM4'),
    ('AM5'),
    ('LGA1200'),
    ('LGA1700'),
    ('LGA1851');

INSERT OR IGNORE INTO memory_gen (name) VALUES
    ('DDR4'),
    ('DDR5');

INSERT OR IGNORE INTO form_factor (name) VALUES
    ('MINI_ITX'),
    ('MICRO_ATX'),
    ('ATX'),
    ('E_ATX');

INSERT OR IGNORE INTO psu_form_factor (name) VALUES
    ('SFX'),
    ('SFX_L'),
    ('ATX');

INSERT OR IGNORE INTO storage_tech (name) VALUES
    ('SATA'),
    ('M2_SATA'),
    ('M2_NVME');

INSERT OR IGNORE INTO storage_type (name) VALUES
    ('HDD'),
    ('SSD');

INSERT OR IGNORE INTO cooler_type (name) VALUES
    ('AIR'),
    ('LIQUID');

INSERT OR IGNORE INTO efficiency_rating (name) VALUES
    ('STANDARD'),
    ('BRONZE'),
    ('SILVER'),
    ('GOLD'),
    ('PLATINUM'),
    ('TITANIUM');

INSERT OR IGNORE INTO chipset (name) VALUES
    ('X870E'), ('X870'), ('B850'), ('X670'), ('X670E'), ('A620'),
    ('Z890'), ('B860'), ('H810'), ('Z790'), ('Z690'), ('B760'),
    ('B660'), ('H710'), ('H610');


-- ============================================================================
-- 2. COMPONENTI - CPU (id 1 .. 11)
-- ============================================================================

INSERT INTO component (id_component, component_type, brand, model, price) VALUES
    (1,  'CPU', 'AMD',   'Ryzen 5 5600X',        149.00),
    (2,  'CPU', 'AMD',   'Ryzen 7 5800X3D',      289.00),
    (3,  'CPU', 'AMD',   'Ryzen 5 7600',         199.00),
    (4,  'CPU', 'AMD',   'Ryzen 7 7700X',        299.00),
    (5,  'CPU', 'AMD',   'Ryzen 7 7800X3D',      389.00),
    (6,  'CPU', 'AMD',   'Ryzen 9 7950X',        549.00),
    (7,  'CPU', 'Intel', 'Core i5-12400F',       129.00),
    (8,  'CPU', 'Intel', 'Core i5-13600K',       269.00),
    (9,  'CPU', 'Intel', 'Core i7-14700K',       389.00),
    (10, 'CPU', 'Intel', 'Core i9-14900K',       549.00),
    (11, 'CPU', 'Intel', 'Core Ultra 7 265K',    399.00);

INSERT INTO cpu (id_component, component_type, socket, cores, threads, base_clock_ghz, tdp_watts, memory_gen, integrated_gpu, cooler_included) VALUES
    (1,  'CPU', 'AM4',     6,  12, 3.70,  65, 'DDR4', 0, 1),
    (2,  'CPU', 'AM4',     8,  16, 3.40, 105, 'DDR4', 0, 0),
    (3,  'CPU', 'AM5',     6,  12, 3.80,  65, 'DDR5', 1, 1),
    (4,  'CPU', 'AM5',     8,  16, 4.50, 105, 'DDR5', 1, 0),
    (5,  'CPU', 'AM5',     8,  16, 4.20, 120, 'DDR5', 1, 0),
    (6,  'CPU', 'AM5',    16,  32, 4.50, 170, 'DDR5', 1, 0),
    (7,  'CPU', 'LGA1700', 6,  12, 2.50,  65, 'DDR4', 0, 1),
    (8,  'CPU', 'LGA1700', 14, 20, 3.50, 125, 'DDR5', 1, 0),
    (9,  'CPU', 'LGA1700', 20, 28, 3.40, 125, 'DDR5', 1, 0),
    (10, 'CPU', 'LGA1700', 24, 32, 3.20, 125, 'DDR5', 1, 0),
    (11, 'CPU', 'LGA1851', 20, 20, 3.90, 125, 'DDR5', 1, 0);


-- ============================================================================
-- 3. COMPONENTI - GPU (id 12 .. 21)
-- ============================================================================

INSERT INTO component (id_component, component_type, brand, model, price) VALUES
    (12, 'GPU', 'AMD',      'Radeon RX 6600',                  199.00),
    (13, 'GPU', 'Sapphire', 'Radeon RX 7600 XT Pulse',         319.00),
    (14, 'GPU', 'Gigabyte', 'Radeon RX 7800 XT Gaming OC',     499.00),
    (15, 'GPU', 'PowerColor','Radeon RX 7900 XTX Hellhound',   929.00),
    (16, 'GPU', 'MSI',      'GeForce RTX 3060 Ventus 2X',      279.00),
    (17, 'GPU', 'Zotac',    'GeForce RTX 4060 Twin Edge',      299.00),
    (18, 'GPU', 'Gigabyte', 'GeForce RTX 4070 Super WindForce', 599.00),
    (19, 'GPU', 'ASUS',     'GeForce RTX 4070 Ti Super TUF',   799.00),
    (20, 'GPU', 'MSI',      'GeForce RTX 4080 Super Gaming X', 999.00),
    (21, 'GPU', 'ASUS',     'GeForce RTX 4090 TUF Gaming',    1799.00);

INSERT INTO gpu (id_component, component_type, tdp_watts, vram_gb, length_mm, slot_width, recommended_psu_watts, power_connectors) VALUES
    (12, 'GPU', 132,  8, 200, 2.00, 450, 1),
    (13, 'GPU', 190, 16, 240, 2.20, 600, 2),
    (14, 'GPU', 263, 16, 280, 2.50, 700, 2),
    (15, 'GPU', 355, 24, 330, 3.00, 800, 3),
    (16, 'GPU', 170, 12, 242, 2.00, 550, 1),
    (17, 'GPU', 115,  8, 210, 2.00, 500, 1),
    (18, 'GPU', 220, 12, 261, 2.50, 650, 1),
    (19, 'GPU', 285, 16, 285, 2.50, 750, 2),
    (20, 'GPU', 320, 16, 304, 3.00, 750, 3),
    (21, 'GPU', 450, 24, 348, 3.65, 850, 3);


-- ============================================================================
-- 4. COMPONENTI - MEMORY / RAM (id 22 .. 31)
-- ============================================================================

INSERT INTO component (id_component, component_type, brand, model, price) VALUES
    (22, 'RAM', 'Corsair',  'Vengeance LPX DDR4-3200 2x8GB',        39.00),
    (23, 'RAM', 'Kingston', 'Fury Beast DDR4-3200 2x16GB',          69.00),
    (24, 'RAM', 'G.Skill',  'Ripjaws V DDR4-3600 2x16GB',           79.00),
    (25, 'RAM', 'Crucial',  'Pro DDR4-3200 4x16GB',                139.00),
    (26, 'RAM', 'Crucial',  'Classic DDR5-4800 1x16GB',             49.00),
    (27, 'RAM', 'Corsair',  'Vengeance DDR5-5600 2x16GB',           89.00),
    (28, 'RAM', 'G.Skill',  'Flare X5 DDR5-6000 2x16GB',           109.00),
    (29, 'RAM', 'Kingston', 'Fury Renegade DDR5-6400 2x16GB',      129.00),
    (30, 'RAM', 'Corsair',  'Dominator Titanium DDR5-6000 2x32GB', 229.00),
    (31, 'RAM', 'G.Skill',  'Trident Z5 RGB DDR5-6400 2x32GB',     249.00);

INSERT INTO memory (id_component, component_type, memory_gen, sticks_qty, stick_capacity_gb, frequency_mhz) VALUES
    (22, 'RAM', 'DDR4', 2,  8, 3200),
    (23, 'RAM', 'DDR4', 2, 16, 3200),
    (24, 'RAM', 'DDR4', 2, 16, 3600),
    (25, 'RAM', 'DDR4', 4, 16, 3200),
    (26, 'RAM', 'DDR5', 1, 16, 4800),
    (27, 'RAM', 'DDR5', 2, 16, 5600),
    (28, 'RAM', 'DDR5', 2, 16, 6000),
    (29, 'RAM', 'DDR5', 2, 16, 6400),
    (30, 'RAM', 'DDR5', 2, 32, 6000),
    (31, 'RAM', 'DDR5', 2, 32, 6400);


-- ============================================================================
-- 5. COMPONENTI - STORAGE (id 32 .. 42)
-- ============================================================================

INSERT INTO component (id_component, component_type, brand, model, price) VALUES
    (32, 'STORAGE', 'Kingston',       'NV2 NVMe PCIe 4.0 500GB',  39.00),
    (33, 'STORAGE', 'Crucial',        'P3 Plus NVMe 1TB',         65.00),
    (34, 'STORAGE', 'Samsung',        '980 PRO NVMe 1TB',         89.00),
    (35, 'STORAGE', 'Samsung',        '990 PRO NVMe 2TB',        169.00),
    (36, 'STORAGE', 'Western Digital','WD_BLACK SN850X 2TB',     159.00),
    (37, 'STORAGE', 'Crucial',        'T700 PCIe 5.0 NVMe 2TB',   249.00),
    (38, 'STORAGE', 'Crucial',        'MX500 SATA SSD 500GB',     45.00),
    (39, 'STORAGE', 'Samsung',        '870 EVO SATA SSD 1TB',     79.00),
    (40, 'STORAGE', 'Western Digital','WD Blue 3.5" HDD 2TB',     55.00),
    (41, 'STORAGE', 'Seagate',        'Barracuda 3.5" HDD 4TB',   85.00),
    (42, 'STORAGE', 'Seagate',        'IronWolf Pro HDD 8TB',    199.00);

INSERT INTO storage (id_component, component_type, storage_type, storage_tech, capacity_gb) VALUES
    (32, 'STORAGE', 'SSD', 'M2_NVME',  500),
    (33, 'STORAGE', 'SSD', 'M2_NVME', 1000),
    (34, 'STORAGE', 'SSD', 'M2_NVME', 1000),
    (35, 'STORAGE', 'SSD', 'M2_NVME', 2000),
    (36, 'STORAGE', 'SSD', 'M2_NVME', 2000),
    (37, 'STORAGE', 'SSD', 'M2_NVME', 2000),
    (38, 'STORAGE', 'SSD', 'SATA',     500),
    (39, 'STORAGE', 'SSD', 'SATA',    1000),
    (40, 'STORAGE', 'HDD', 'SATA',    2000),
    (41, 'STORAGE', 'HDD', 'SATA',    4000),
    (42, 'STORAGE', 'HDD', 'SATA',    8000);


-- ============================================================================
-- 6. COMPONENTI - MOTHERBOARD (id 43 .. 53)
-- ============================================================================

INSERT INTO component (id_component, component_type, brand, model, price) VALUES
    (43, 'MOTHERBOARD', 'ASUS',    'PRIME A620M-K',                 89.00),
    (44, 'MOTHERBOARD', 'ASRock',  'B850M Pro RS',                 149.00),
    (45, 'MOTHERBOARD', 'MSI',     'MAG B850 TOMAHAWK WIFI',       219.00),
    (46, 'MOTHERBOARD', 'ASUS',    'TUF GAMING B850-PLUS',         239.00),
    (47, 'MOTHERBOARD', 'Gigabyte','X870 AORUS ELITE WIFI7',       289.00),
    (48, 'MOTHERBOARD', 'ASUS',    'ROG STRIX X870E-E GAMING',     469.00),
    (49, 'MOTHERBOARD', 'MSI',     'MPG B850I EDGE WIFI',          239.00),
    (50, 'MOTHERBOARD', 'ASUS',    'PRIME H610M-K D4',              79.00),
    (51, 'MOTHERBOARD', 'Gigabyte','B760 GAMING X DDR4',           139.00),
    (52, 'MOTHERBOARD', 'MSI',     'PRO B760-P WIFI',              159.00),
    (53, 'MOTHERBOARD', 'ASUS',    'ROG MAXIMUS Z790 HERO',        549.00);

INSERT INTO motherboard (id_component, component_type, socket, chipset, form_factor, memory_gen, ram_slots, max_memory_gb, max_memory_speed_mhz, pcie_x16_slots, m2_slots, sata_ports) VALUES
    (43, 'MOTHERBOARD', 'AM5',     'A620',  'MICRO_ATX', 'DDR5', 2,  96, 6400, 1, 1, 4),
    (44, 'MOTHERBOARD', 'AM5',     'B850',  'MICRO_ATX', 'DDR5', 4, 192, 7200, 1, 2, 4),
    (45, 'MOTHERBOARD', 'AM5',     'B850',  'ATX',       'DDR5', 4, 192, 8000, 2, 3, 4),
    (46, 'MOTHERBOARD', 'AM5',     'B850',  'ATX',       'DDR5', 4, 192, 8000, 2, 3, 4),
    (47, 'MOTHERBOARD', 'AM5',     'X870',  'ATX',       'DDR5', 4, 192, 8000, 2, 3, 4),
    (48, 'MOTHERBOARD', 'AM5',     'X870E', 'ATX',       'DDR5', 4, 192, 8400, 2, 5, 4),
    (49, 'MOTHERBOARD', 'AM5',     'B850',  'MINI_ITX',  'DDR5', 2,  96, 8000, 1, 2, 2),
    (50, 'MOTHERBOARD', 'LGA1700', 'H610',  'MICRO_ATX', 'DDR4', 2,  64, 3200, 1, 1, 4),
    (51, 'MOTHERBOARD', 'LGA1700', 'B760',  'ATX',       'DDR4', 4, 128, 4800, 1, 3, 4),
    (52, 'MOTHERBOARD', 'LGA1700', 'B760',  'ATX',       'DDR5', 4, 192, 7000, 2, 2, 4),
    (53, 'MOTHERBOARD', 'LGA1700', 'Z790',  'ATX',       'DDR5', 4, 192, 7800, 2, 5, 4);


-- ============================================================================
-- 7. COMPONENTI - POWER SUPPLY (id 54 .. 63)
-- ============================================================================

INSERT INTO component (id_component, component_type, brand, model, price) VALUES
    (54, 'POWER_SUPPLY', 'be quiet!',  'System Power 10 550W',     59.00),
    (55, 'POWER_SUPPLY', 'Corsair',    'CX650 650W Bronze',        69.00),
    (56, 'POWER_SUPPLY', 'Seasonic',   'Focus GX-650 650W Gold',   99.00),
    (57, 'POWER_SUPPLY', 'Corsair',    'RM750e 750W Gold',        109.00),
    (58, 'POWER_SUPPLY', 'be quiet!',  'Pure Power 12 M 850W',    129.00),
    (59, 'POWER_SUPPLY', 'Corsair',    'RM1000x 1000W Gold',      179.00),
    (60, 'POWER_SUPPLY', 'Seasonic',   'Prime TX-1000 Titanium',  289.00),
    (61, 'POWER_SUPPLY', 'be quiet!',  'Dark Power Pro 13 1200W', 349.00),
    (62, 'POWER_SUPPLY', 'Corsair',    'SF750 750W Platinum SFX', 149.00),
    (63, 'POWER_SUPPLY', 'SilverStone','SX800-LTI 800W SFX-L',    189.00);

INSERT INTO power_supply (id_component, component_type, wattage, efficiency_rating, form_factor, pcie_connectors) VALUES
    (54, 'POWER_SUPPLY',  550, 'BRONZE',   'ATX',   2),
    (55, 'POWER_SUPPLY',  650, 'BRONZE',   'ATX',   2),
    (56, 'POWER_SUPPLY',  650, 'GOLD',     'ATX',   4),
    (57, 'POWER_SUPPLY',  750, 'GOLD',     'ATX',   4),
    (58, 'POWER_SUPPLY',  850, 'GOLD',     'ATX',   4),
    (59, 'POWER_SUPPLY', 1000, 'GOLD',     'ATX',   6),
    (60, 'POWER_SUPPLY', 1000, 'TITANIUM', 'ATX',   6),
    (61, 'POWER_SUPPLY', 1200, 'TITANIUM', 'ATX',   6),
    (62, 'POWER_SUPPLY',  750, 'PLATINUM', 'SFX',   4),
    (63, 'POWER_SUPPLY',  800, 'PLATINUM', 'SFX_L', 4);


-- ============================================================================
-- 8. COMPONENTI - PC CASE (id 64 .. 73)
-- ============================================================================

INSERT INTO component (id_component, component_type, brand, model, price) VALUES
    (64, 'CASE', 'Cooler Master', 'MasterBox NR200P',       99.00),
    (65, 'CASE', 'SSUPD',         'Meshlicious Mini-ITX',  119.00),
    (66, 'CASE', 'ASUS',          'Prime AP201 MicroATX',   85.00),
    (67, 'CASE', 'Fractal Design','Pop Mini Air RGB',       89.00),
    (68, 'CASE', 'NZXT',          'H5 Flow',                89.00),
    (69, 'CASE', 'Fractal Design','Meshify 2 Compact',     129.00),
    (70, 'CASE', 'Corsair',       '4000D Airflow',         104.00),
    (71, 'CASE', 'Lian Li',       'O11 Dynamic EVO',       159.00),
    (72, 'CASE', 'Fractal Design','Torrent Black RGB',     189.00),
    (73, 'CASE', 'be quiet!',     'Dark Base Pro 901',     299.00);

INSERT INTO pc_case (id_component, component_type, power_draw_watts, max_form_factor, max_psu_form_factor, max_gpu_length_mm, max_cooler_height_mm, expansion_slots, drive_bays, max_radiator_mm) VALUES
    (64, 'CASE',  5, 'MINI_ITX',  'SFX_L', 330, 155, 2, 2, 280),
    (65, 'CASE',  4, 'MINI_ITX',  'ATX',   336,  73, 3, 2, 280),
    (66, 'CASE',  5, 'MICRO_ATX', 'ATX',   338, 170, 4, 3, 360),
    (67, 'CASE',  6, 'MICRO_ATX', 'ATX',   365, 170, 4, 2, 240),
    (68, 'CASE',  5, 'ATX',       'ATX',   365, 165, 7, 2, 280),
    (69, 'CASE',  6, 'ATX',       'ATX',   341, 169, 7, 4, 360),
    (70, 'CASE',  6, 'ATX',       'ATX',   360, 170, 7, 4, 360),
    (71, 'CASE',  8, 'E_ATX',     'ATX',   422, 167, 8, 6, 360),
    (72, 'CASE', 10, 'E_ATX',     'ATX',   423, 188, 7, 6, 420),
    (73, 'CASE', 12, 'E_ATX',     'ATX',   495, 190, 8, 7, 420);


-- ============================================================================
-- 9. COMPONENTI - COOLING (id 74 .. 83)
-- ============================================================================

INSERT INTO component (id_component, component_type, brand, model, price) VALUES
    (74, 'COOLING', 'Thermalright', 'Assassin X 120 Refined SE',   19.00),
    (75, 'COOLING', 'DeepCool',     'AK400 Performance Air',       34.00),
    (76, 'COOLING', 'be quiet!',    'Pure Rock 2 Black',           39.00),
    (77, 'COOLING', 'Thermalright', 'Peerless Assassin 120 SE',    36.00),
    (78, 'COOLING', 'Noctua',       'NH-D15 chromax.black',       109.00),
    (79, 'COOLING', 'be quiet!',    'Dark Rock Pro 5',             99.00),
    (80, 'COOLING', 'Arctic',       'Liquid Freezer III 240',      79.00),
    (81, 'COOLING', 'Arctic',       'Liquid Freezer III 280',      89.00),
    (82, 'COOLING', 'NZXT',         'Kraken 360 RGB',             179.00),
    (83, 'COOLING', 'Corsair',      'iCUE H150i Elite LCD 360',   189.00);

INSERT INTO cooler (id_component, component_type, cooler_type, socket, max_tdp_watts, height_mm, radiator_size_mm) VALUES
    (74, 'COOLING', 'AIR',    'AM4',     150, 148,  NULL),
    (75, 'COOLING', 'AIR',    'AM5',     180, 155,  NULL),
    (76, 'COOLING', 'AIR',    'LGA1700', 150, 155,  NULL),
    (77, 'COOLING', 'AIR',    'AM5',     240, 155,  NULL),
    (78, 'COOLING', 'AIR',    'AM5',     250, 165,  NULL),
    (79, 'COOLING', 'AIR',    'LGA1700', 270, 168,  NULL),
    (80, 'COOLING', 'LIQUID', 'AM5',     250, NULL,  240),
    (81, 'COOLING', 'LIQUID', 'AM5',     300, NULL,  280),
    (82, 'COOLING', 'LIQUID', 'LGA1700', 320, NULL,  360),
    (83, 'COOLING', 'LIQUID', 'LGA1851', 320, NULL,  360);


-- ============================================================================
-- 10. COMPONENTI - PERIPHERAL (id 84 .. 93)
-- ============================================================================

INSERT INTO component (id_component, component_type, brand, model, price) VALUES
    (84, 'PERIPHERAL', 'Logitech', 'G502 HERO Gaming Mouse',        49.00),
    (85, 'PERIPHERAL', 'Razer',    'DeathAdder V3 Pro Mouse',       69.00),
    (86, 'PERIPHERAL', 'Keychron', 'K2 Wireless Mechanical Keyboard',79.00),
    (87, 'PERIPHERAL', 'Corsair',  'K70 RGB PRO Mechanical Keyboard',129.00),
    (88, 'PERIPHERAL', 'LG',       'UltraGear 27GP850-B 27" 165Hz', 299.00),
    (89, 'PERIPHERAL', 'Dell',     'S2722DGM 27" Curved 165Hz',     229.00),
    (90, 'PERIPHERAL', 'ASUS',     'ROG Swift OLED PG27AQDM 27" 240Hz', 799.00),
    (91, 'PERIPHERAL', 'HyperX',   'Cloud II Wireless Gaming Headset', 79.00),
    (92, 'PERIPHERAL', 'Creative', 'Pebble Pro 2.0 Desktop Speakers', 59.00),
    (93, 'PERIPHERAL', 'Logitech', 'C920 HD Pro Webcam',            69.00);

INSERT INTO peripheral (id_component, component_type, power_draw_watts) VALUES
    (84, 'PERIPHERAL',  2),
    (85, 'PERIPHERAL',  2),
    (86, 'PERIPHERAL',  3),
    (87, 'PERIPHERAL',  5),
    (88, 'PERIPHERAL', 40),
    (89, 'PERIPHERAL', 35),
    (90, 'PERIPHERAL', 45),
    (91, 'PERIPHERAL',  2),
    (92, 'PERIPHERAL', 10),
    (93, 'PERIPHERAL',  3);


-- ============================================================================
-- 11. BUILD DI ESEMPIO
-- ============================================================================

INSERT INTO build (id_build, nome) VALUES
    (1, 'Mid-Range Gaming AM5 Rig'),
    (2, 'High-End Intel Workstation'),
    (3, 'Compact Mini-ITX Gaming Rig'),
    (4, 'Budget Entry-Level PC');

-- Build 1: Mid-Range Gaming AM5 Rig
-- CPU: Ryzen 7 7800X3D (id 5), GPU: RTX 4070 Super (id 18), RAM: Flare X5 DDR5 32GB (id 28),
-- Storage: Samsung 980 PRO 1TB (id 34) + WD Blue 2TB (id 40), Mobo: MAG B850 TOMAHAWK (id 45),
-- PSU: RM750e (id 57), Case: Meshify 2 Compact (id 69), Cooler: Liquid Freezer III 280 (id 81),
-- Peripherals: G502 (id 84), UltraGear 27" (id 88)
INSERT INTO build_component (id_build, id_component, quantity) VALUES
    (1, 5,  1),
    (1, 18, 1),
    (1, 28, 1),
    (1, 34, 1),
    (1, 40, 1),
    (1, 45, 1),
    (1, 57, 1),
    (1, 69, 1),
    (1, 81, 1),
    (1, 84, 1),
    (1, 88, 1);

-- Build 2: High-End Intel Workstation
-- CPU: Core i9-14900K (id 10), GPU: RTX 4090 TUF (id 21), RAM: Trident Z5 DDR5 64GB (id 31),
-- Storage: Samsung 990 PRO 2TB (id 35) + Barracuda 4TB (id 41), Mobo: ROG Z790 HERO (id 53),
-- PSU: Dark Power Pro 1200W (id 61), Case: O11 Dynamic EVO (id 71), Cooler: Kraken 360 (id 82),
-- Peripherals: K70 Keyboard (id 87), ASUS OLED Monitor (id 90)
INSERT INTO build_component (id_build, id_component, quantity) VALUES
    (2, 10, 1),
    (2, 21, 1),
    (2, 31, 1),
    (2, 35, 1),
    (2, 41, 1),
    (2, 53, 1),
    (2, 61, 1),
    (2, 71, 1),
    (2, 82, 1),
    (2, 87, 1),
    (2, 90, 1);

-- Build 3: Compact Mini-ITX Gaming Rig
-- CPU: Ryzen 5 7600 (id 3), GPU: RTX 4060 (id 17), RAM: Vengeance DDR5 32GB (id 27),
-- Storage: Kingston NV2 500GB (id 32), Mobo: B850I EDGE (id 49),
-- PSU: SF750 (id 62), Case: NR200P (id 64), Cooler: Peerless Assassin 120 (id 77),
-- Peripherals: DeathAdder V3 (id 85), Keychron K2 (id 86)
INSERT INTO build_component (id_build, id_component, quantity) VALUES
    (3, 3,  1),
    (3, 17, 1),
    (3, 27, 1),
    (3, 32, 1),
    (3, 49, 1),
    (3, 62, 1),
    (3, 64, 1),
    (3, 77, 1),
    (3, 85, 1),
    (3, 86, 1);

-- Build 4: Budget Entry-Level PC
-- CPU: Core i5-12400F (id 7), GPU: Radeon RX 6600 (id 12), RAM: Vengeance LPX DDR4 16GB (id 22),
-- Storage: Crucial MX500 500GB (id 38), Mobo: PRIME H610M-K (id 50),
-- PSU: System Power 10 550W (id 54), Case: Pop Mini Air (id 67), Cooler: Pure Rock 2 (id 76),
-- Peripherals: G502 (id 84), Dell S2722DGM (id 89)
INSERT INTO build_component (id_build, id_component, quantity) VALUES
    (4, 7,  1),
    (4, 12, 1),
    (4, 22, 1),
    (4, 38, 1),
    (4, 50, 1),
    (4, 54, 1),
    (4, 67, 1),
    (4, 76, 1),
    (4, 84, 1),
    (4, 89, 1);
