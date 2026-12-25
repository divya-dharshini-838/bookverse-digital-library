INSERT INTO loan_policy (member_role, loan_days, max_books, fine_per_day, max_renewals) VALUES
('STUDENT', 14, 4, 2.00, 2),
('FACULTY', 30, 10, 1.50, 3),
('LIBRARIAN', 30, 8, 0.00, 3),
('ADMIN', 30, 10, 0.00, 3);

INSERT INTO category (id, name, slug, description, accent_color, icon_name) VALUES
(1, 'Computer Science', 'computer-science', 'Coding, algorithms, AI, and distributed systems.', '#CDEBFF', 'Cpu'),
(2, 'Design & Creativity', 'design-creativity', 'UX design, typography, storytelling, and visual arts.', '#FF9874', 'Palette'),
(3, 'Science & Discovery', 'science-discovery', 'Physics, biology, astronomy, and curious minds.', '#CDEFD5', 'FlaskConical'),
(4, 'Storytelling & Fiction', 'storytelling-fiction', 'Imaginative novels, classics, and graphic stories.', '#E8DCFF', 'BookHeart'),
(5, 'Mathematics', 'mathematics', 'Algebra, logic, probability, and elegant proofs.', '#F9C74F', 'Sigma'),
(6, 'History & Culture', 'history-culture', 'Civilizations, ideas, memoirs, and world heritage.', '#FFD9C7', 'Landmark'),
(7, 'Business & Strategy', 'business-strategy', 'Startups, leadership, economics, and product craft.', '#D4F0F7', 'TrendingUp'),
(8, 'Mindfulness & Growth', 'mindfulness-growth', 'Habits, learning skills, and personal development.', '#E2F5E5', 'Sparkles');

INSERT INTO author (id, name, bio) VALUES
(1, 'Don Norman', 'Cognitive scientist and author known for human-centered design.'),
(2, 'Austin Kleon', 'Artist and writer exploring creativity in the digital age.'),
(3, 'Carl Sagan', 'Astrophysicist, cosmologist, and gifted science communicator.'),
(4, 'Cal Newport', 'Computer science professor writing about deep focus and learning.'),
(5, 'Martin Fowler', 'Software architect and pioneer of refactoring and agile craft.'),
(6, 'Thomas H. Cormen', 'Professor Emeritus and co-author of Introduction to Algorithms.'),
(7, 'Andy Weir', 'Sci-fi novelist celebrated for accurate, joyful problem solving.'),
(8, 'James Clear', 'Author and speaker focused on habits and continuous improvement.'),
(9, 'Yuval Noah Harari', 'Historian exploring humanity, culture, and future technology.'),
(10, 'Eric Evans', 'Software thought leader and creator of Domain-Driven Design.'),
(11, 'Kazuo Ishiguro', 'Nobel Prize-winning novelist exploring memory and humanity.'),
(12, 'Jordan Ellenberg', 'Mathematician making geometry and probability playful and clear.'),
(13, 'Julie Zhuo', 'Former VP of Design at Facebook writing on product leadership.'),
(14, 'Richard Feynman', 'Nobel-winning physicist famed for curiosity and clear teaching.'),
(15, 'Chip Heath & Dan Heath', 'Brothers researching why ideas stick and how moments shape us.'),
(16, 'George Orwell', 'Iconic novelist and essayist on society, language, and truth.');

INSERT INTO book (id, isbn, title, subtitle, publisher, publication_year, department, language, shelf_code, cover_color, cover_accent, description, featured) VALUES
(1, '9780465050659', 'The Design of Everyday Things', 'Revised & Expanded Edition', 'Basic Books', 2013, 'Design', 'English', 'DS-A1-01', '#34265C', '#F9C74F', 'A joyful classic showing how thoughtful design turns confusing objects into intuitive companions.', TRUE),
(2, '9780761169253', 'Steal Like an Artist', '10 Things Nobody Told You About Being Creative', 'Workman Publishing', 2012, 'Design', 'English', 'DS-B2-04', '#FF9874', '#FFF8E7', 'A playful, illustrated manifesto reminding every student that creativity is a remix of curiosity.', TRUE),
(3, '9780345539434', 'Cosmos', 'A Personal Voyage', 'Ballantine Books', 2013, 'Physics', 'English', 'SC-A1-02', '#26385C', '#CDEBFF', 'A luminous journey across galaxies, human history, and our shared curiosity about the universe.', TRUE),
(4, '9781455586691', 'Deep Work', 'Rules for Focused Success in a Distracted World', 'Grand Central', 2016, 'Computer Science', 'English', 'MG-C1-05', '#254C3C', '#CDEFD5', 'Practical strategies for mastering hard things quickly and producing work that truly matters.', TRUE),
(5, '9780134757599', 'Refactoring', 'Improving the Design of Existing Code', 'Addison-Wesley', 2018, 'Computer Science', 'English', 'CS-A2-03', '#34265C', '#E8DCFF', 'Step-by-step techniques for turning tangled codebases into clean, readable software.', TRUE),
(6, '9780262046305', 'Introduction to Algorithms', '4th Edition', 'MIT Press', 2022, 'Computer Science', 'English', 'CS-A1-01', '#2B3A67', '#F9C74F', 'The friendly, comprehensive university companion to algorithms and data structures.', TRUE),
(7, '9780593135204', 'Project Hail Mary', 'A Novel', 'Ballantine Books', 2021, 'Literature', 'English', 'FC-D1-08', '#4F3568', '#FF9874', 'An unforgettable interstellar puzzle filled with humor, friendship, and scientific wonder.', TRUE),
(8, '9780735211292', 'Atomic Habits', 'Tiny Changes, Remarkable Results', 'Avery', 2018, 'Management', 'English', 'MG-A1-03', '#3C4F41', '#F9C74F', 'An easy-to-apply guide to building good study routines and breaking unhelpful patterns.', TRUE),
(9, '9780062316097', 'Sapiens', 'A Brief History of Humankind', 'Harper', 2015, 'History', 'English', 'HS-A1-01', '#5E3A2E', '#F9C74F', 'A sweeping story of how humans imagined cities, books, science, and modern society.', FALSE),
(10, '9780321125217', 'Domain-Driven Design', 'Tackling Complexity in Software', 'Addison-Wesley', 2003, 'Computer Science', 'English', 'CS-B3-02', '#263C56', '#CDEBFF', 'Learn how great software teams model rich real-world domains through shared language.', FALSE),
(11, '9780593318171', 'Klara and the Sun', 'A Novel', 'Knopf', 2021, 'Literature', 'English', 'FC-B2-04', '#6E4C5E', '#FFF8E7', 'A tender, luminous story about an artificial friend observing human kindness and hope.', FALSE),
(12, '9780143127550', 'How Not to Be Wrong', 'The Power of Mathematical Thinking', 'Penguin', 2015, 'Mathematics', 'English', 'MA-A1-02', '#2A4E5E', '#F9C74F', 'Witty stories revealing how hidden math shapes sports, science, and everyday decisions.', FALSE),
(13, '9780735219564', 'The Making of a Manager', 'What to Do When Everyone Looks to You', 'Portfolio', 2019, 'Management', 'English', 'BM-A2-01', '#5A3B5D', '#FF9874', 'Warm, actionable advice for new leaders, team leads, and creative collaborators.', FALSE),
(14, '9780393316049', 'Surely Youre Joking Mr. Feynman', 'Adventures of a Curious Character', 'W. W. Norton', 1997, 'Physics', 'English', 'SC-B1-06', '#2D3A4B', '#CDEFD5', 'Delightful anecdotes celebrating curiosity, playful experiments, and fearless learning.', FALSE),
(15, '9781400064281', 'Made to Stick', 'Why Some Ideas Survive and Others Die', 'Random House', 2007, 'Management', 'English', 'BM-B1-03', '#6A3F2B', '#F9C74F', 'A memorable blueprint for presenting research, stories, and ideas that people remember.', FALSE),
(16, '9780451524935', 'Nineteen Eighty-Four', 'Classic Edition', 'Signet', 1950, 'Literature', 'English', 'FC-A1-02', '#252525', '#FF9874', 'The timeless novel examining language, memory, and independent thought.', FALSE);

INSERT INTO book_author (book_id, author_id) VALUES
(1,1),(2,2),(3,3),(4,4),(5,5),(6,6),(7,7),(8,8),
(9,9),(10,10),(11,11),(12,12),(13,13),(14,14),(15,15),(16,16);

INSERT INTO book_category (book_id, category_id) VALUES
(1,2),(2,2),(2,8),(3,3),(4,8),(4,1),(5,1),(6,1),(6,5),
(7,4),(8,8),(9,6),(10,1),(11,4),(12,5),(13,7),(14,3),(15,7),(16,4),(16,6);

INSERT INTO book_copy (id, book_id, barcode, status, item_condition, acquired_on) VALUES
(1,1,'BV-1001','AVAILABLE','NEW','2026-01-10'),
(2,1,'BV-1002','AVAILABLE','GOOD','2026-01-10'),
(3,2,'BV-1003','AVAILABLE','NEW','2026-02-12'),
(4,2,'BV-1004','AVAILABLE','GOOD','2026-02-12'),
(5,3,'BV-1005','AVAILABLE','GOOD','2026-03-01'),
(6,3,'BV-1006','AVAILABLE','NEW','2026-03-01'),
(7,4,'BV-1007','AVAILABLE','NEW','2026-03-14'),
(8,4,'BV-1008','AVAILABLE','GOOD','2026-03-14'),
(9,5,'BV-1009','AVAILABLE','GOOD','2026-04-02'),
(10,5,'BV-1010','AVAILABLE','NEW','2026-04-02'),
(11,6,'BV-1011','AVAILABLE','GOOD','2026-04-20'),
(12,6,'BV-1012','AVAILABLE','NEW','2026-04-20'),
(13,7,'BV-1013','AVAILABLE','NEW','2026-05-05'),
(14,8,'BV-1014','AVAILABLE','GOOD','2026-05-19'),
(15,8,'BV-1015','AVAILABLE','GOOD','2026-05-19'),
(16,9,'BV-1016','AVAILABLE','GOOD','2026-06-01'),
(17,10,'BV-1017','AVAILABLE','GOOD','2026-06-15'),
(18,11,'BV-1018','AVAILABLE','NEW','2026-07-02'),
(19,12,'BV-1019','AVAILABLE','GOOD','2026-07-18'),
(20,12,'BV-1020','AVAILABLE','NEW','2026-07-18'),
(21,13,'BV-1021','AVAILABLE','GOOD','2026-08-11'),
(22,14,'BV-1022','AVAILABLE','GOOD','2026-08-25'),
(23,15,'BV-1023','AVAILABLE','GOOD','2026-09-09'),
(24,16,'BV-1024','AVAILABLE','GOOD','2026-09-21'),
(25,1,'BV-1025','AVAILABLE','NEW','2026-10-03'),
(26,5,'BV-1026','AVAILABLE','GOOD','2026-10-14'),
(27,6,'BV-1027','AVAILABLE','NEW','2026-11-01'),
(28,8,'BV-1028','AVAILABLE','NEW','2026-11-12');
