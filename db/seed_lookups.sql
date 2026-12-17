-- ============================================================================
-- SEED LOOKUPS: Popolamento tabelle dizionario / lookup
-- I valori coincidono con i nomi degli enum Java.
-- ============================================================================

PRAGMA foreign_keys = ON;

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
