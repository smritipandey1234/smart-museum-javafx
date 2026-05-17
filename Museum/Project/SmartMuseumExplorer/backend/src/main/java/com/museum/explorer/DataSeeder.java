package com.museum.explorer;

import com.museum.explorer.entity.*;
import com.museum.explorer.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * DataSeeder: Runs once on startup to populate the database
 * with sample categories, dynasties, regions, and 40+ artifacts.
 * Only seeds if tables are empty.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired private CategoryRepository categoryRepo;
    @Autowired private DynastyRepository dynastyRepo;
    @Autowired private RegionRepository regionRepo;
    @Autowired private ArtifactRepository artifactRepo;

    @Override
    public void run(String... args) throws Exception {
        // Only seed if database is empty
        if (categoryRepo.count() > 0) {
            System.out.println("Database already seeded. Skipping...");
            return;
        }

        System.out.println("Seeding database with sample data...");

        // ---- CATEGORIES ----
        Category sculptures = categoryRepo.save(new Category("Sculptures"));
        Category coins = categoryRepo.save(new Category("Coins"));
        Category inscriptions = categoryRepo.save(new Category("Inscriptions"));
        Category ritualObjects = categoryRepo.save(new Category("Ritual Objects"));
        Category paintings = categoryRepo.save(new Category("Paintings"));
        Category manuscripts = categoryRepo.save(new Category("Manuscripts"));

        // ---- DYNASTIES ----
        Dynasty maurya = dynastyRepo.save(new Dynasty("Maurya Dynasty", -322, -185));
        Dynasty gupta = dynastyRepo.save(new Dynasty("Gupta Dynasty", 320, 550));
        Dynasty chola = dynastyRepo.save(new Dynasty("Chola Dynasty", 848, 1279));
        Dynasty mughal = dynastyRepo.save(new Dynasty("Mughal Dynasty", 1526, 1857));
        Dynasty kushana = dynastyRepo.save(new Dynasty("Kushana Dynasty", 30, 375));
        Dynasty pallava = dynastyRepo.save(new Dynasty("Pallava Dynasty", 275, 897));
        Dynasty rashtrakuta = dynastyRepo.save(new Dynasty("Rashtrakuta Dynasty", 753, 982));
        Dynasty vijayanagara = dynastyRepo.save(new Dynasty("Vijayanagara Empire", 1336, 1646));
        Dynasty satavahana = dynastyRepo.save(new Dynasty("Satavahana Dynasty", -230, 220));
        Dynasty pala = dynastyRepo.save(new Dynasty("Pala Dynasty", 750, 1174));

        // ---- REGIONS ----
        Region southIndia = regionRepo.save(new Region("South India"));
        Region northIndia = regionRepo.save(new Region("North India"));
        Region gandhara = regionRepo.save(new Region("Gandhara (Pakistan/Afghanistan)"));
        Region bengal = regionRepo.save(new Region("Bengal"));
        Region deccan = regionRepo.save(new Region("Deccan Plateau"));
        Region rajputana = regionRepo.save(new Region("Rajputana"));
        Region mathura = regionRepo.save(new Region("Mathura"));
        Region odisha = regionRepo.save(new Region("Odisha"));
        Region gujarat = regionRepo.save(new Region("Gujarat"));
        Region kashmir = regionRepo.save(new Region("Kashmir"));

        // ---- ARTIFACTS (40+) ----

        // 1. Nataraja Bronze
        saveArtifact("ART001", "Nataraja - Lord of Dance", sculptures, chola, southIndia,
            "Bronze", "10th–11th Century CE", "10th Century CE",
            "National Museum, New Delhi",
            "Shiva as Nataraja",
            "The Nataraja is one of the finest Chola bronzes. Shiva is depicted as the cosmic dancer performing the Ananda Tandava dance. He stands within a ring of flames representing the cosmic fire of creation and destruction. The raised left leg and four arms convey motion, while the lower right hand shows Abhaya mudra (fear not gesture).",
            "/images/artifacts/art001.jpg", "https://www.nationalmuseumindia.gov.in");

        // 2. Standing Buddha - Gandhara
        saveArtifact("ART002", "Standing Buddha - Gandhara Style", sculptures, kushana, gandhara,
            "Grey Schist Stone", "2nd Century CE", "2nd Century CE",
            "National Museum, New Delhi",
            "Buddha Shakyamuni",
            "This standing Buddha from the Gandhara region shows strong Hellenistic influence — the wavy hair, toga-like robes, and naturalistic facial features reflect Greek artistic traditions blended with Indian Buddhist iconography. The right hand is in Abhaya mudra. This style emerged after Alexander the Great's campaigns.",
            "/images/artifacts/art002.jpg", "https://www.nationalmuseumindia.gov.in");

        // 3. Ashoka Rock Edict
        saveArtifact("ART003", "Ashoka Rock Edict - Brahmi Script", inscriptions, maurya, northIndia,
            "Sandstone", "3rd Century BCE", "3rd Century BCE",
            "National Museum, New Delhi",
            "Dharma Proclamation",
            "This rock edict inscribed in Brahmi script contains Emperor Ashoka's edicts promoting non-violence, religious tolerance, and moral conduct. After the devastating Kalinga War, Ashoka embraced Buddhism and inscribed his principles on rocks across his vast empire. These edicts are among the earliest deciphered scripts of the Indian subcontinent.",
            "/images/artifacts/art003.jpg", "https://www.nationalmuseumindia.gov.in");

        // 4. Gupta Gold Coin
        saveArtifact("ART004", "Gupta Dynasty Gold Coin - Chandragupta II", coins, gupta, northIndia,
            "Gold", "4th–5th Century CE", "4th Century CE",
            "National Museum, New Delhi",
            "Chandragupta II on horseback",
            "This gold dinar from the Gupta period depicts Chandragupta II (Vikramaditya) mounted on horseback, holding a bow. The reverse shows the goddess Lakshmi seated on a lotus. Gupta coinage is considered the finest gold coinage of ancient India, representing the peak of numismatic art during the Golden Age.",
            "/images/artifacts/art004.jpg", "https://www.nationalmuseumindia.gov.in");

        // 5. Uma Maheshvara Sculpture
        saveArtifact("ART005", "Uma-Maheshvara - Shiva and Parvati", sculptures, gupta, deccan,
            "Red Sandstone", "5th Century CE", "5th Century CE",
            "National Museum, New Delhi",
            "Shiva and Parvati",
            "This sculpture depicts Shiva (Maheshvara) seated with his consort Uma (Parvati) on Mount Kailash. The composition shows divine domesticity — Parvati leans affectionately against Shiva while divine attendants and Nandi the bull are present in the background. This is a popular theme in Gupta-era sculpture.",
            "/images/artifacts/art005.jpg", "https://www.nationalmuseumindia.gov.in");

        // 6. Krishna Lifting Govardhan
        saveArtifact("ART006", "Krishna Lifting Govardhan Hill", sculptures, vijayanagara, southIndia,
            "Bronze", "14th Century CE", "14th Century CE",
            "Government Museum, Chennai",
            "Krishna - Govardhandhari",
            "This bronze depicts the young Krishna lifting the Govardhan Hill on his little finger to shelter villagers from Indra's torrential rains. Krishna is shown with one arm raised above his head. This iconographic form is called Govardhanadhari and is popular in South Indian temple sculpture and bronzes.",
            "/images/artifacts/art006.jpg", "https://www.nationalmuseumindia.gov.in");

        // 7. Shiva Lingam with Yoni
        saveArtifact("ART007", "Ekamukha Shiva Lingam", ritualObjects, gupta, mathura,
            "Red Sandstone", "5th Century CE", "5th Century CE",
            "State Museum, Lucknow",
            "Shiva Lingam",
            "This Ekamukha (single-faced) Shiva Lingam has the face of Shiva carved in relief on its shaft. The lingam is the aniconic symbol of Shiva and is worshipped in temples across India. The face shows Shiva in a meditative state with matted hair, third eye, and serene expression.",
            "/images/artifacts/art007.jpg", "https://www.nationalmuseumindia.gov.in");

        // 8. Temple Inscription - Chola
        saveArtifact("ART008", "Brihadisvara Temple Inscription", inscriptions, chola, southIndia,
            "Granite Stone", "11th Century CE", "11th Century CE",
            "Brihadisvara Temple, Thanjavur",
            "Royal Decree - Temple Donation",
            "This inscription in Tamil and Grantha script records donations made by King Rajaraja I (985-1014 CE) to the Brihadisvara temple. The inscriptions list gold, silver, jewels, land grants, and the number of devadasi dancers assigned to temple service. The Chola kings used such inscriptions to assert royal authority and devotion.",
            "/images/artifacts/art008.jpg", "https://www.nationalmuseumindia.gov.in");

        // 9. Terracotta Figurine - Harappa
        saveArtifact("ART009", "Mother Goddess Terracotta Figurine", sculptures, maurya, northIndia,
            "Terracotta", "2500 BCE - 1700 BCE", "3rd Millennium BCE",
            "National Museum, New Delhi",
            "Mother Goddess / Fertility Goddess",
            "This terracotta figurine of a female figure decorated with elaborate headdress and jewelry is a classic example of Harappan art. Such figurines are found across Indus Valley Civilization sites and are believed to represent a mother goddess or fertility deity. The exaggerated features and ornaments are characteristic of this tradition.",
            "/images/artifacts/art009.jpg", "https://www.nationalmuseumindia.gov.in");

        // 10. Chola Bronze - Parvati
        saveArtifact("ART010", "Parvati - Chola Period Bronze", sculptures, chola, southIndia,
            "Bronze", "11th Century CE", "11th Century CE",
            "National Museum, New Delhi",
            "Goddess Parvati",
            "This exquisite Chola bronze depicts Parvati, consort of Shiva, standing in the tribhanga (triple-flexion) pose. The goddess wears an elaborate crown, jewels, and flowing garments. Her right hand is in varada mudra (gift-giving) and the left hangs gracefully at her side. Chola bronzes are considered the pinnacle of South Indian metalwork.",
            "/images/artifacts/art010.jpg", "https://www.nationalmuseumindia.gov.in");

        // 11. Mughal Miniature Painting
        saveArtifact("ART011", "Mughal Court Scene - Jahangir Holding Globe", paintings, mughal, northIndia,
            "Gouache on Paper", "17th Century CE", "17th Century CE",
            "National Museum, New Delhi",
            "Emperor Jahangir",
            "This Mughal miniature painting shows Emperor Jahangir holding a globe, symbolizing his claim to world sovereignty. The fine brushwork, rich colors using lapis lazuli and gold, and the meticulous rendering of textiles are hallmarks of Mughal painting. The style blends Persian miniature traditions with Indian and European influences.",
            "/images/artifacts/art011.jpg", "https://www.nationalmuseumindia.gov.in");

        // 12. Mauryan Polished Pillar Capital
        saveArtifact("ART012", "Ashokan Lion Capital - Sarnath", sculptures, maurya, northIndia,
            "Chunar Sandstone", "3rd Century BCE", "3rd Century BCE",
            "Sarnath Museum, Varanasi",
            "Four Lions (National Emblem of India)",
            "The Lion Capital of Ashoka is the national emblem of India. Originally crowning the Ashokan pillar at Sarnath, it features four lions standing back-to-back on a circular abacus decorated with a wheel (Dharma Chakra), a bull, horse, elephant, and lion. The abacus rests on a lotus-shaped base. The polish on Mauryan stone is remarkably preserved.",
            "/images/artifacts/art012.jpg", "https://www.nationalmuseumindia.gov.in");

        // 13. Satavahana Coins
        saveArtifact("ART013", "Satavahana Lead Coin - King Gautamiputra", coins, satavahana, deccan,
            "Lead", "2nd Century CE", "2nd Century CE",
            "Andhra Pradesh State Museum, Hyderabad",
            "Elephant and Ship",
            "Lead coins of the Satavahana dynasty are unique in Indian numismatics. This coin bears the elephant symbol on the obverse and a ship on the reverse, indicating the Satavahanas' maritime trade connections. The elephant was a symbol of royal power while the ship denotes trade across the Arabian Sea and Bay of Bengal.",
            "/images/artifacts/art013.jpg", "https://www.nationalmuseumindia.gov.in");

        // 14. Pala Bronze - Tara
        saveArtifact("ART014", "Green Tara - Pala Period Bronze", sculptures, pala, bengal,
            "Bronze with gilt", "9th Century CE", "9th Century CE",
            "Indian Museum, Kolkata",
            "Tara - Buddhist Goddess",
            "This gilt bronze figure of Tara, the most revered female bodhisattva in Mahayana and Vajrayana Buddhism, is from the Pala period. Tara is shown seated in the Lalitasana (royal ease) pose with her right foot stepping forward. Her serene face, elaborate crown, and fine jewelry are characteristic of the Pala school of art.",
            "/images/artifacts/art014.jpg", "https://www.nationalmuseumindia.gov.in");

        // 15. Pallava Stone Sculpture - Mahishasuramardini
        saveArtifact("ART015", "Mahishasuramardini - Goddess Durga Slaying Buffalo Demon", sculptures, pallava, southIndia,
            "Granite", "7th Century CE", "7th Century CE",
            "Mahabalipuram Shore Temple, Tamil Nadu",
            "Goddess Durga / Mahishasuramardini",
            "This monumental rock carving at Mahabalipuram depicts Durga in her form as Mahishasuramardini (Slayer of the Buffalo Demon). The multi-armed goddess holds weapons in each hand and is shown in a dynamic battle pose against Mahisha. The sculpture is carved from a single large boulder and is a masterpiece of Pallava rock-cut art.",
            "/images/artifacts/art015.jpg", "https://www.nationalmuseumindia.gov.in");

        // 16. Rajput Miniature - Ragamala
        saveArtifact("ART016", "Ragamala Painting - Bhairavi Ragini", paintings, mughal, rajputana,
            "Opaque watercolor on paper", "17th Century CE", "17th Century CE",
            "National Museum, New Delhi",
            "Bhairavi Ragini - Female Devotee",
            "Ragamala paintings are illustrated musical guides depicting ragas (musical modes) as human scenes. This painting from Rajputana shows the Bhairavi ragini — a solitary woman in devotional mood, typically performed in the early morning. The warm ochre tones, stylized trees, and architectural backdrop are typical of the Mewar school of painting.",
            "/images/artifacts/art016.jpg", "https://www.nationalmuseumindia.gov.in");

        // 17. Kushana Buddha - Mathura School
        saveArtifact("ART017", "Seated Buddha - Mathura School", sculptures, kushana, mathura,
            "Spotted Red Sandstone", "2nd Century CE", "2nd Century CE",
            "Mathura Museum, Uttar Pradesh",
            "Buddha in Dhyana Mudra",
            "The Mathura school of Buddhist art developed simultaneously with the Gandhara school but relied on purely Indian traditions. This seated Buddha shows the characteristic features: shaven head with ushnisha, transparent thin robe clinging to the body, and the dhyana mudra (meditation gesture). Mathura artisans pioneered the canonical image of the Buddha.",
            "/images/artifacts/art017.jpg", "https://www.nationalmuseumindia.gov.in");

        // 18. Coin - Kanishka Gold Dinar
        saveArtifact("ART018", "Kanishka Gold Dinar with Buddha Image", coins, kushana, gandhara,
            "Gold", "2nd Century CE", "2nd Century CE",
            "National Museum, New Delhi",
            "Buddha standing - 'Boddo' inscription",
            "This gold dinar of the Kushana emperor Kanishka I is historically significant as one of the earliest coins to bear the image of the Buddha. The coin is inscribed with the Bactrian word 'BODDO' (Buddha). On the obverse stands the king offering at an altar. Kanishka was a great patron of Buddhism and held the Fourth Buddhist Council.",
            "/images/artifacts/art018.jpg", "https://www.nationalmuseumindia.gov.in");

        // 19. Odisha Temple Sculpture
        saveArtifact("ART019", "Surya - Sun God Sculpture from Konark", sculptures, vijayanagara, odisha,
            "Green Chlorite Stone", "13th Century CE", "13th Century CE",
            "National Museum, New Delhi",
            "Surya - Sun God",
            "This sculpture from the Sun Temple at Konark, Odisha, depicts Surya, the Sun God, dressed in Northern (Scythian) style clothing with boots and a long tunic, reflecting the Kushana influence on Surya iconography. He holds two lotuses and is flanked by attendants. The green chlorite stone was specifically used for main deity images at Konark.",
            "/images/artifacts/art019.jpg", "https://www.nationalmuseumindia.gov.in");

        // 20. Vijayanagara Bronze - Hanuman
        saveArtifact("ART020", "Hanuman - Vijayanagara Period Bronze", sculptures, vijayanagara, southIndia,
            "Bronze", "15th Century CE", "15th Century CE",
            "Government Museum, Chennai",
            "Hanuman - Vira Anjaneya",
            "This powerful Vijayanagara bronze depicts Hanuman in the Vira (heroic) posture, standing with his right hand raised in blessing and left hand holding the mace. Hanuman was the chosen deity of the Vijayanagara kings. The sturdy proportions and elaborate crown jewels are characteristic of Vijayanagara bronze casting.",
            "/images/artifacts/art020.jpg", "https://www.nationalmuseumindia.gov.in");

        // 21 - 40: Additional artifacts
        saveArtifact("ART021", "Vishnu Trivikrama - Three Strides", sculptures, gupta, northIndia,
            "Terracotta", "5th Century CE", "5th Century CE",
            "Patna Museum, Bihar",
            "Vishnu as Vamana / Trivikrama",
            "This terracotta panel depicts Vishnu in his Trivikrama form — measuring the three worlds in three strides as the dwarf Vamana. The dynamic figure with three legs raised at different levels conveys cosmic motion. Gupta terracotta art from Bihar and Bengal is among the finest in India.",
            "/images/artifacts/art021.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART022", "Indus Valley Priest-King", sculptures, maurya, northIndia,
            "Steatite (Soapstone)", "2500–2000 BCE", "3rd Millennium BCE",
            "National Museum, Karachi / replica in New Delhi",
            "Priest-King of Mohenjo-daro",
            "One of the most iconic objects from the Indus Valley Civilization, this steatite bust is of a bearded figure wearing a robe decorated with trefoil patterns. He may represent a priest, king, or both — the Indus script remains undeciphered so his identity is debated. Originally had inlaid eyes possibly of shell and bitumen.",
            "/images/artifacts/art022.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART023", "Ramayana Manuscript Page - Mewar", manuscripts, mughal, rajputana,
            "Ink and pigment on paper", "17th Century CE", "17th Century CE",
            "National Museum, New Delhi",
            "Rama, Sita, Lakshmana",
            "This illustrated page from the Ramayana manuscript of the Mewar school shows the forest exile of Rama, Sita, and Lakshmana. The Mewar style is characterized by bold outlines, flat planes of vibrant color, stylized trees, and architectural elements. The Maharanas of Mewar were prolific patrons of illustrated manuscripts.",
            "/images/artifacts/art023.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART024", "Punch-Marked Silver Coin - Magadha", coins, maurya, northIndia,
            "Silver", "4th Century BCE", "4th Century BCE",
            "National Museum, New Delhi",
            "Sun and geometric symbols",
            "These punch-marked coins are among the earliest coinage in India, predating the Maurya empire. They bear several punched symbols — the sun, the six-armed symbol, a mountain, a tree, and geometric patterns. Each symbol may represent different kingdoms or guilds who controlled trade in the Ganga plain.",
            "/images/artifacts/art024.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART025", "Ganesha Seated on Lotus Throne", sculptures, rashtrakuta, deccan,
            "Black Basalt", "9th Century CE", "9th Century CE",
            "Ellora Caves Museum, Maharashtra",
            "Ganesha - Elephant-headed deity",
            "This beautifully carved black basalt sculpture from the Rashtrakuta period shows the four-armed Ganesha seated on a throne of lotuses. He holds a modaka (sweet) in his lower right hand and a lotus in his upper left. Ganesha is worshipped as the remover of obstacles and patron of arts. The Rashtrakuta sculptors at Ellora produced magnificent works.",
            "/images/artifacts/art025.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART026", "Lakshmi Narayana - Vishnu and Lakshmi", sculptures, chola, southIndia,
            "Bronze", "12th Century CE", "12th Century CE",
            "Government Museum, Chennai",
            "Vishnu and Lakshmi",
            "This processional bronze group shows Vishnu with his consort Lakshmi seated on his left knee. Vishnu holds the conch and discus in his upper hands. The intimate composition and refined casting make this a masterpiece of late Chola metalwork. Such bronzes were used in temple processions (utsava murti) during festivals.",
            "/images/artifacts/art026.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART027", "Yakshi Figure - Sanchi Stupa", sculptures, satavahana, deccan,
            "Sandstone", "1st Century BCE", "1st Century BCE",
            "Archaeological Museum, Sanchi",
            "Yakshi - Tree Spirit",
            "This celebrated yakshi figure was part of the east gateway (torana) of the Great Stupa at Sanchi. The yakshi (female nature spirit) clings to a mango tree in an S-shaped pose, her weight transferred onto one hip. The sensuous form, elaborate jewelry, and naturalistic carving are examples of early Indian figurative sculpture at its finest.",
            "/images/artifacts/art027.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART028", "Bodhisattva Padmapani - Ajanta Cave 1", paintings, gupta, deccan,
            "Fresco (Tempera on lime plaster)", "5th Century CE", "5th Century CE",
            "Ajanta Caves, Maharashtra",
            "Bodhisattva Avalokiteshvara",
            "The Padmapani Bodhisattva painting in Cave 1 at Ajanta is one of the most celebrated works of ancient Indian art. The figure holds a blue lotus and is depicted with a dark-skinned prince-like appearance, wearing a jeweled crown and ornaments. The melancholic, downcast eyes convey compassion. The painting exemplifies the classical Gupta ideal of beauty.",
            "/images/artifacts/art028.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART029", "Copper Plate Grant - Chola", inscriptions, chola, southIndia,
            "Copper", "10th Century CE", "10th Century CE",
            "Government Museum, Chennai",
            "Chola Royal Grant",
            "This copper plate inscription records a land grant by a Chola king to a Brahmin community. Written in Tamil and Sanskrit, these copper plates (tamra shasana) were given as proof of ownership. They typically describe the genealogy of the king, the recipient, the boundaries of the donated land, and the witnesses present.",
            "/images/artifacts/art029.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART030", "Nataraj Shiva - Dancing Form Small", ritualObjects, chola, southIndia,
            "Bronze", "12th Century CE", "12th Century CE",
            "National Museum, New Delhi",
            "Shiva Nataraja",
            "A smaller processional Nataraja used in home worship (grhya puja). The composition is identical to temple Natarajas but sized for personal devotion. The detailed casting shows all iconographic elements: the prabhavali (halo of flames), the trampled Apasmara (demon of ignorance), the drum, fire, and the gesture of grace.",
            "/images/artifacts/art030.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART031", "Dvarapala - Temple Guardian Figure", sculptures, pallava, southIndia,
            "Granite", "8th Century CE", "8th Century CE",
            "Kailasanatha Temple, Kanchipuram",
            "Dvarapala (Temple Guardian)",
            "This massive Dvarapala (doorkeeper/guardian) sculpture flanks the entrance of the Kailasanatha temple built by the Pallava king Rajasimha. Holding a club and carrying a shield, this fierce figure warns off evil from the sacred space. The muscular body, crown, and elaborate ornaments distinguish Pallava temple guardians.",
            "/images/artifacts/art031.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART032", "Vishnu Anantashayana - Reclining Vishnu", sculptures, pallava, southIndia,
            "Rock-cut Granite", "7th Century CE", "7th Century CE",
            "Mahabalipuram, Tamil Nadu",
            "Vishnu reclining on Shesha Naga",
            "This monumental panel relief at Mahabalipuram shows Vishnu reclining on the cosmic serpent Ananta Shesha. Vishnu dreams the universe into existence as Brahma rises from his navel on a lotus. Lakshmi massages his feet while divine figures attend. The composition, carved from a single hillside, is 14 feet long and a masterwork of Pallava art.",
            "/images/artifacts/art032.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART033", "Mughal Jade Dagger - Khanjar", ritualObjects, mughal, northIndia,
            "White Nephrite Jade with rubies", "17th Century CE", "17th Century CE",
            "National Museum, New Delhi",
            "Imperial Weapon",
            "This magnificent khanjar (curved dagger) has a white nephrite jade hilt shaped like a horse head, inlaid with rubies and gold in the kundan technique. The blade is watered steel. Jade objects were highly prized in the Mughal court, influenced by Timurid traditions from Central Asia. Mughal jades are among the finest in the world.",
            "/images/artifacts/art033.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART034", "Stupa Railing Pillar - Mathura", sculptures, kushana, mathura,
            "Spotted Red Sandstone", "2nd Century CE", "2nd Century CE",
            "Mathura Museum",
            "Yaksha and floral motifs",
            "This stupa railing pillar (vedika stambha) from Mathura is carved with lush floral scrolls (purna ghata) and a yaksha figure emerging from the vegetation. Stupa railings marked the sacred boundary of the stupa. The scrolling floral patterns are emblematic of Kushana-period Mathura art and influenced Buddhist art throughout Asia.",
            "/images/artifacts/art034.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART035", "Dhokra Metal Figure - Tribal Warrior", sculptures, satavahana, deccan,
            "Brass (lost-wax casting)", "2nd Century CE", "2nd Century CE",
            "National Museum, New Delhi",
            "Tribal warrior figure",
            "Dhokra is a form of non-ferrous metal casting using the lost-wax (cire perdue) technique practiced in tribal communities of central India. This warrior figure with an elongated body, decorative armor, and stylized features reflects an unbroken tradition of metal casting going back over 4000 years to the Harappan bronze figurines.",
            "/images/artifacts/art035.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART036", "Saraswati Statue - Gupta Period", sculptures, gupta, northIndia,
            "Buff Sandstone", "5th Century CE", "5th Century CE",
            "National Museum, New Delhi",
            "Goddess Saraswati with Veena",
            "This Gupta-period Saraswati is seated holding the veena (lute). The goddess of learning, arts, and wisdom is identified by her musical instrument. The soft, rounded features and the diaphanous treatment of drapery are hallmarks of the idealized Gupta sculptural style, often described as the Indian equivalent of the classical Greek ideal.",
            "/images/artifacts/art036.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART037", "Kalachakra Mandala - Pala Period", ritualObjects, pala, bengal,
            "Bronze with inlay", "10th Century CE", "10th Century CE",
            "Indian Museum, Kolkata",
            "Kalachakra - Buddhist Cosmic Diagram",
            "This bronze ritual object represents the Kalachakra (Wheel of Time) mandala — a complex cosmic diagram used in Vajrayana Buddhist initiation rituals. The concentric circles represent different realms of existence with deities at each level. The Pala kings of Bengal were great patrons of Vajrayana Buddhism and Nalanda University.",
            "/images/artifacts/art037.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART038", "Indra on Airavata - Elephant Mount", sculptures, rashtrakuta, deccan,
            "Black Basalt", "8th Century CE", "8th Century CE",
            "Ellora Caves, Maharashtra",
            "Indra - King of Gods on Airavata",
            "Carved in Ellora Cave 15 (Das Avatara), this panel shows Indra, the king of gods, seated on his three-headed white elephant Airavata. Indra holds the thunderbolt (vajra). This cave was originally built as a Jain cave but later converted to Hindu use — reflecting the religious plurality of the Rashtrakuta period.",
            "/images/artifacts/art038.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART039", "Tambura - Classical Music Instrument", ritualObjects, vijayanagara, southIndia,
            "Teak wood, gourds, brass", "16th Century CE", "16th Century CE",
            "Government Museum, Chennai",
            "Musical Instrument - Drone",
            "This tambura (tanpura) from the Vijayanagara period is made of seasoned teak wood with a gourd resonator. The Vijayanagara Empire was renowned for its patronage of Carnatic classical music. The tambura provides the drone note in Indian classical music performances and is associated with the goddess Saraswati.",
            "/images/artifacts/art039.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART040", "Sunga Period Ivory Comb - Vidisha", sculptures, maurya, deccan,
            "Ivory", "2nd Century BCE", "2nd Century BCE",
            "National Museum, New Delhi",
            "Palace scene",
            "This ivory comb from Vidisha (near Sanchi) is carved with a palace scene showing women at their toilet, musicians, and floral patterns. The intricate relief carving on ivory is typical of the Sunga period arts that flourished after the Maurya empire. Vidisha was a major artistic center and the hometown of Devi, wife of Ashoka.",
            "/images/artifacts/art040.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART041", "Apsara Celestial Dancer - Khajuraho", sculptures, rashtrakuta, northIndia,
            "Sandstone", "10th Century CE", "10th Century CE",
            "Archaeological Museum, Khajuraho",
            "Apsara / Surasundari",
            "This bracket figure from Khajuraho shows an apsara (celestial dancer) applying kajal to her eyes. The sensuous posture, elaborate jewelry, and transparent garments capture the Chandela artistic ideal. Khajuraho sculptures represent the pinnacle of medieval Indian figurative art, exploring all aspects of human experience including the sacred erotic.",
            "/images/artifacts/art041.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART042", "Vaishnavite Inscription - Sanskrit", inscriptions, gupta, northIndia,
            "Sandstone", "4th Century CE", "4th Century CE",
            "National Museum, New Delhi",
            "Vishnu / Garuda pillar",
            "The Heliodorus Pillar inscription at Vidisha is one of the earliest known Sanskrit inscriptions in India. It was erected by Heliodorus, a Greek ambassador from Taxila, who converted to Vaishnavism. The inscription proclaims his devotion to Vasudeva (Vishnu) and contains early references to Bhagavatism. This shows the influence of Indian religion on foreigners.",
            "/images/artifacts/art042.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART043", "Kashmir Bronze - Vishnu Vaikuntha", sculptures, gupta, kashmir,
            "Bronze with inlay", "8th Century CE", "8th Century CE",
            "Sri Pratap Singh Museum, Srinagar",
            "Vishnu Vaikuntha - Triple-headed form",
            "This Kashmir bronze depicts the unique Vaikuntha Vishnu with three heads: the central human face, a boar face (Varaha) on the right, and a lion face (Narasimha) on the left. This form is rarely depicted elsewhere but is characteristic of Kashmir's distinct artistic tradition, which blended Indian and Central Asian influences.",
            "/images/artifacts/art043.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART044", "Gujarat Jain Tirthankara", sculptures, rashtrakuta, gujarat,
            "Marble", "11th Century CE", "11th Century CE",
            "Dilwara Temples, Mount Abu, Rajasthan",
            "Rishabhanatha - First Tirthankara",
            "This white marble sculpture depicts Rishabhanatha, the first of the 24 Jain Tirthankaras (spiritual teachers), in the kayotsarga standing meditation pose. The characteristic marks of a Tirthankara include the symbol on the chest (bull for Rishabha), elongated earlobes, and calm expression. Jain marble sculpture reached its zenith in Gujarat and Rajasthan.",
            "/images/artifacts/art044.jpg", "https://www.nationalmuseumindia.gov.in");

        saveArtifact("ART045", "Pallava Shore Temple Inscription", inscriptions, pallava, southIndia,
            "Granite", "8th Century CE", "8th Century CE",
            "Shore Temple, Mahabalipuram",
            "Rajasimha's Titles",
            "This granite inscription on the Shore Temple at Mahabalipuram records the long list of titles of the Pallava king Rajasimha (Narasimhavarman II). Such eulogy inscriptions (prasasti) follow a literary convention praising the king's valor, genealogy, and piety. They are valuable historical documents for reconstructing Pallava history.",
            "/images/artifacts/art045.jpg", "https://www.nationalmuseumindia.gov.in");

        System.out.println("✓ Database seeded with " + artifactRepo.count() + " artifacts!");
        System.out.println("✓ Categories: " + categoryRepo.count());
        System.out.println("✓ Dynasties: " + dynastyRepo.count());
        System.out.println("✓ Regions: " + regionRepo.count());
    }

    // Helper method to create and save artifacts
    private void saveArtifact(String code, String name, Category category, Dynasty dynasty,
                               Region region, String material, String period, String century,
                               String museum, String deity, String description,
                               String imagePath, String sourceUrl) {
        Artifact a = new Artifact();
        a.setArtifactCode(code);
        a.setName(name);
        a.setCategory(category);
        a.setDynasty(dynasty);
        a.setRegion(region);
        a.setMaterial(material);
        a.setPeriod(period);
        a.setCentury(century);
        a.setMuseumName(museum);
        a.setDeityOrMotif(deity);
        a.setDescription(description);
        a.setImagePath(imagePath);
        a.setSourceUrl(sourceUrl);
        artifactRepo.save(a);
    }
}
