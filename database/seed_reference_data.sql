-- Reference Data Seeding Script
INSERT INTO species (common_name, scientific_name, conservation_status, dietary_class) VALUES
('Bengal Tiger', 'Panthera tigris tigris', 'Endangered', 'Carnivore'),
('Asian Elephant', 'Elephas maximus', 'Endangered', 'Herbivore'),
('Red Panda', 'Ailurus fulgens', 'Endangered', 'Herbivore'),
('Indian Peafowl', 'Pavo cristatus', 'Least Concern', 'Omnivore'),
('Marsh Crocodile', 'Crocodylus palustris', 'Vulnerable', 'Carnivore');

INSERT INTO enclosures (enclosure_code, name, enclosure_type, capacity, location_zone) VALUES
('ENC-AF-01', 'Tiger Forest Sanctuary', 'Open Moated', 4, 'North Zone'),
('ENC-AF-02', 'Elephant Savannah Reserve', 'Paddock Arena', 6, 'East Zone'),
('ENC-AS-01', 'Canopy Red Panda Enclosure', 'Aviary Mesh Habitat', 5, 'Highland Zone'),
('ENC-REP-01', 'Mugger Marsh Lagoon', 'Aquatic Enclosure', 8, 'Wetland Zone');

INSERT INTO medicines (name, category, unit, current_stock, reorder_threshold, storage_conditions, unit_cost) VALUES
('Amoxicillin Trihydrate 500mg', 'Antibiotic', 'Tabs', 150.0, 50.0, 'Cool Dry Place', 1.25),
('Meloxicam 15mg/ml', 'NSAID/Analgesic', 'Vials', 45.0, 15.0, 'Refrigerated 4C', 18.50),
('Ivermectin 1% Injectable', 'Antiparasitic', 'Vials', 12.0, 10.0, 'Protect from light', 22.00),
('Enrofloxacin 100mg/ml', 'Broad-Spectrum Antibiotic', 'Bottles', 8.0, 15.0, 'Room Temperature', 29.00),
('Multivitamin Oral Paste', 'Supplement', 'Tubes', 60.0, 20.0, 'Cool Dry Place', 8.75);