package com.placementprep.config;

import com.placementprep.model.*;
import com.placementprep.model.enums.*;
import com.placementprep.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Populates initial sample data into MySQL on first startup when the database is empty.
 * Ensures demo accounts have valid BCrypt-encoded passwords and every module has rich test records.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final InterviewExperienceRepository experienceRepository;
    private final InterviewQuestionRepository questionRepository;
    private final BookmarkRepository bookmarkRepository;
    private final FeedbackRepository feedbackRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CompanyRepository companyRepository,
                           InterviewExperienceRepository experienceRepository,
                           InterviewQuestionRepository questionRepository,
                           BookmarkRepository bookmarkRepository,
                           FeedbackRepository feedbackRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.experienceRepository = experienceRepository;
        this.questionRepository = questionRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.feedbackRepository = feedbackRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // Database already seeded
        }

        // 1. Seed Users (1 Admin + 3 Students)
        User admin = createUser("PlacementPrep Admin", "admin@placementprep.com", "admin123",
                Role.ADMIN, "PlacementPrep Cell", "Administration", 2024,
                "Platform administrator moderating campus interview stories and company profiles.");

        User aarav = createUser("Aarav Sharma", "aarav.sharma@college.edu", "student123",
                Role.STUDENT, "NIT Surathkal", "Computer Science & Engineering", 2026,
                "Final year CSE student preparing for backend and SDE roles.");

        User priya = createUser("Priya Nair", "priya.nair@college.edu", "student123",
                Role.STUDENT, "RV College of Engineering", "Information Science", 2026,
                "Full-stack Java and React enthusiast.");

        User rohan = createUser("Rohan Verma", "rohan.verma@college.edu", "student123",
                Role.STUDENT, "VIT Vellore", "Computer Science", 2025,
                "Placed at Amazon; happy to help juniors with DSA and CS fundamentals.");

        userRepository.saveAll(List.of(admin, aarav, priya, rohan));

        // 2. Seed Companies
        Company amazon = createCompany("Amazon", "Cloud & E-Commerce", "https://www.amazon.jobs",
                "Bengaluru / Hyderabad", "Focuses heavily on DSA, Leadership Principles, and scalable system design.", "#0f4c81");
        Company tcs = createCompany("TCS Digital", "IT Services & Consulting", "https://www.tcs.com",
                "Mumbai, India", "Hires engineering graduates for Digital and Prime roles with aptitude + technical rounds.", "#1e3a8a");
        Company infosys = createCompany("Infosys", "IT Consulting & Digital", "https://www.infosys.com",
                "Bengaluru, India", "Tests core programming, DBMS, OOP, and communication skills.", "#0369a1");
        Company microsoft = createCompany("Microsoft", "Enterprise Software & Cloud", "https://careers.microsoft.com",
                "Hyderabad / Bengaluru", "Evaluates problem-solving, clean code, OS/DBMS concepts, and product thinking.", "#1d4ed8");
        Company zoho = createCompany("Zoho", "SaaS & Product Engineering", "https://www.zoho.com",
                "Chennai, India", "Known for hands-on C/Java console application design and strong coding rounds.", "#1e40af");
        Company flipkart = createCompany("Flipkart", "E-Commerce Technology", "https://www.flipkartcareers.com",
                "Bengaluru, India", "Challenging DSA, machine coding, and problem-solving rounds.", "#2563eb");

        companyRepository.saveAll(List.of(amazon, tcs, infosys, microsoft, zoho, flipkart));

        // 3. Seed Interview Experiences
        InterviewExperience exp1 = createExperience(
                rohan, amazon, "SDE Intern / SDE-1", LocalDate.of(2026, 9, 14), 4,
                Difficulty.HARD, FinalResult.SELECTED,
                "1. Difference between Process and Thread.\n2. Indexing in MySQL and B+ Trees.\n3. Java HashMap internal working and collision handling.\n4. Virtual memory and paging.",
                "1. Longest Substring Without Repeating Characters (Sliding Window).\n2. Lowest Common Ancestor in a Binary Tree.\n3. Course Schedule (Topological Sort).",
                "Tell me about a time you solved a tough bug under a tight deadline (Amazon Leadership Principles: Ownership & Dive Deep).",
                "Round 1 was an Online Assessment on HackerRank with 2 medium-hard DSA problems and work-style simulation. Rounds 2 and 3 were live technical coding interviews where interviewers checked time/space complexity and edge cases. Round 4 was a Bar Raiser focusing on CS fundamentals and Leadership Principles.",
                "Practice Medium LeetCode problems on Trees, Graphs, and Sliding Window. Always think aloud during interviews and prepare 3 STAR-format stories for Leadership Principles."
        );

        InterviewExperience exp2 = createExperience(
                priya, tcs, "Systems Engineer (TCS Digital)", LocalDate.of(2026, 8, 22), 3,
                Difficulty.MEDIUM, FinalResult.SELECTED,
                "1. Explain all four OOP principles with real Java examples.\n2. Difference between Primary Key, Unique Key, and Foreign Key.\n3. SQL Joins (INNER vs LEFT JOIN).\n4. TCP vs UDP.",
                "1. Check if two strings are anagrams.\n2. Find the second largest element in an array without sorting.",
                "Why do you want to join TCS? Are you comfortable relocating and working in flexible shifts?",
                "Round 1 was the TCS NQT exam covering aptitude, verbal, and 2 coding questions. Round 2 combined Technical and Managerial questions based heavily on my Spring Boot mini-project. Round 3 was a friendly HR discussion.",
                "Be thorough with every line on your resume. Explain your academic projects clearly—architecture, database schema, and challenges solved."
        );

        InterviewExperience exp3 = createExperience(
                aarav, zoho, "Software Developer", LocalDate.of(2026, 10, 3), 4,
                Difficulty.MEDIUM, FinalResult.SELECTED,
                "1. Memory management in Java (Stack vs Heap).\n2. Normalization up to BCNF.\n3. Exception handling best practices.",
                "Round 2: 5 C/Java pattern & array manipulation problems.\nRound 3: Design a Console-based Railway Ticket Reservation System with RAC and Waiting List in 2.5 hours.",
                "Where do you see yourself in 3 years? How do you handle constructive feedback?",
                "Zoho has very practical rounds without typical aptitude tricks. Round 3 (Advanced Programming) tested modular OOP design—clean classes, separation of concerns, and handling cancellation edge cases.",
                "Practice building console applications using OOP (Taxi Booking, Library Management, Ticket Reservation). Clean code structure matters more than fancy frameworks."
        );

        InterviewExperience exp4 = createExperience(
                aarav, microsoft, "Software Engineer Intern", LocalDate.of(2026, 9, 28), 3,
                Difficulty.HARD, FinalResult.REJECTED,
                "1. Deadlock conditions and prevention.\n2. REST API idempotency.\n3. CAP theorem basics.",
                "1. Merge K Sorted Linked Lists.\n2. LRU Cache implementation using HashMap + Doubly Linked List.",
                "Why Microsoft? Describe a project where you collaborated with teammates.",
                "Cleared the online coding round easily. In Technical Round 1, I solved Merge K Lists using a Min-Heap. In Round 2, I struggled slightly with pointer manipulation edge cases in LRU Cache.",
                "Write bug-free code on paper or plain text editors without IDE autocomplete. Dry-run your solution with null and single-element edge cases."
        );

        InterviewExperience exp5 = createExperience(
                priya, infosys, "Specialist Programmer (SP)", LocalDate.of(2026, 10, 12), 2,
                Difficulty.MEDIUM, FinalResult.PENDING,
                "1. Difference between Abstract Class and Interface in Java.\n2. ACID properties with transaction examples.\n3. HTTP status codes (200, 201, 400, 401, 403, 500).",
                "1. Dynamic Programming: Coin Change minimum coins.\n2. Binary Search on Answer (Aggressive Cows variant).",
                "Tell me about your strengths and how you stay updated with new technologies.",
                "Infosys Specialist Programmer test had 3 coding problems (Easy, Medium, Hard). Technical interview lasted 45 minutes covering DP, SQL queries, and my REST API project.",
                "Revise standard DP patterns and practice writing clean SQL queries with GROUP BY and HAVING."
        );

        InterviewExperience exp6 = createExperience(
                rohan, flipkart, "SDE-1 (Campus)", LocalDate.of(2026, 11, 2), 3,
                Difficulty.HARD, FinalResult.SELECTED,
                "1. Database indexing and query optimization.\n2. Thread safety and synchronized keyword in Java.",
                "Machine Coding Round: Build an in-memory Ride-Sharing CLI application in 90 minutes.\nDSA Round: Rotten Oranges (BFS) and Trapping Rain Water.",
                "Why e-commerce scale engineering excites you?",
                "Flipkart's machine coding round evaluated SOLID principles, modular packages, and working demo execution. The interviewer specifically appreciated clean exception handling.",
                "Practice timed 90-minute machine coding problems and make sure your code compiles and runs cleanly before adding extra features."
        );

        experienceRepository.saveAll(List.of(exp1, exp2, exp3, exp4, exp5, exp6));

        // 4. Seed Interview Questions across ALL 7 Categories
        List<InterviewQuestion> questions = List.of(
                // JAVA
                createQuestion(QuestionCategory.JAVA, Difficulty.EASY, "TCS Digital", admin,
                        "What is the difference between JDK, JRE, and JVM?",
                        "JVM runs Java bytecode; JRE = JVM + core libraries to run Java apps; JDK = JRE + compiler (javac) and dev tools."),
                createQuestion(QuestionCategory.JAVA, Difficulty.MEDIUM, "Amazon", admin,
                        "How does HashMap work internally in Java 8+?",
                        "Uses an array of buckets (Node<K,V>). Key's hashCode() determines bucket index. Collisions form a linked list, converting to a Red-Black Tree when bucket size reaches TREEIFY_THRESHOLD (8)."),
                createQuestion(QuestionCategory.JAVA, Difficulty.MEDIUM, "Infosys", priya,
                        "Explain the difference between String, StringBuilder, and StringBuffer.",
                        "String is immutable. StringBuilder is mutable and fast (not thread-safe). StringBuffer is mutable and synchronized (thread-safe)."),

                // PYTHON
                createQuestion(QuestionCategory.PYTHON, Difficulty.EASY, "Infosys", admin,
                        "What is the difference between a List and a Tuple in Python?",
                        "Lists are mutable ([]), support item modification, and use slightly more memory. Tuples are immutable (()), faster, and can be used as dictionary keys."),
                createQuestion(QuestionCategory.PYTHON, Difficulty.MEDIUM, "Microsoft", admin,
                        "What are Python decorators and how do they work?",
                        "Decorators are higher-order functions that wrap another function to extend its behavior without modifying its source code, using @decorator_name syntax."),
                createQuestion(QuestionCategory.PYTHON, Difficulty.MEDIUM, "TCS Digital", aarav,
                        "Explain GIL (Global Interpreter Lock) in Python.",
                        "A mutex in CPython that allows only one thread to execute Python bytecode at a time, making CPU-bound multithreading limited while I/O-bound threads still benefit."),

                // DBMS
                createQuestion(QuestionCategory.DBMS, Difficulty.EASY, "TCS Digital", admin,
                        "What are ACID properties in a database transaction?",
                        "Atomicity (all or nothing), Consistency (valid state transitions), Isolation (concurrent transactions don't interfere), Durability (committed changes persist)."),
                createQuestion(QuestionCategory.DBMS, Difficulty.MEDIUM, "Amazon", admin,
                        "What is the difference between Clustered and Non-Clustered Index?",
                        "Clustered index determines the physical order of data rows in a table (only 1 per table, usually Primary Key). Non-clustered index stores pointers to actual rows separately."),
                createQuestion(QuestionCategory.DBMS, Difficulty.MEDIUM, "Zoho", rohan,
                        "Write an SQL query to find the second highest salary from an Employees table.",
                        "SELECT MAX(salary) FROM employees WHERE salary < (SELECT MAX(salary) FROM employees); (or using DENSE_RANK())."),

                // OS
                createQuestion(QuestionCategory.OS, Difficulty.MEDIUM, "Microsoft", admin,
                        "What are the four Coffman conditions required for a Deadlock?",
                        "1. Mutual Exclusion, 2. Hold and Wait, 3. No Preemption, 4. Circular Wait. Breaking any one prevents deadlock."),
                createQuestion(QuestionCategory.OS, Difficulty.EASY, "Infosys", admin,
                        "Explain the difference between a Process and a Thread.",
                        "A process has its own isolated memory space (heavyweight). Threads within a process share heap/code memory while having separate stacks and registers (lightweight)."),
                createQuestion(QuestionCategory.OS, Difficulty.HARD, "Amazon", admin,
                        "What is Thrashing in Virtual Memory and how is it prevented?",
                        "Thrashing occurs when the CPU spends more time swapping pages between RAM and disk than executing instructions. Prevented via Working Set model or Page Fault Frequency control."),

                // CN
                createQuestion(QuestionCategory.CN, Difficulty.EASY, "TCS Digital", admin,
                        "Compare TCP and UDP protocols.",
                        "TCP is connection-oriented, reliable, ordered, and slower (HTTP, SMTP). UDP is connectionless, faster, no delivery guarantee (video streaming, DNS, gaming)."),
                createQuestion(QuestionCategory.CN, Difficulty.MEDIUM, "Microsoft", admin,
                        "What happens behind the scenes when you type a URL in a browser?",
                        "DNS lookup -> TCP 3-way handshake -> TLS handshake (HTTPS) -> HTTP GET request -> Server response -> Browser parses HTML/CSS/JS and renders DOM."),
                createQuestion(QuestionCategory.CN, Difficulty.MEDIUM, "Flipkart", admin,
                        "Explain the difference between HTTP methods PUT and PATCH, and what idempotency means.",
                        "PUT replaces the entire resource and is idempotent (repeating it yields the same state). PATCH applies partial updates."),

                // DSA
                createQuestion(QuestionCategory.DSA, Difficulty.MEDIUM, "Amazon", rohan,
                        "How do you detect a cycle in a Linked List in O(1) space?",
                        "Use Floyd's Cycle Detection (slow moves 1 step, fast moves 2 steps). If they meet, a cycle exists."),
                createQuestion(QuestionCategory.DSA, Difficulty.HARD, "Microsoft", admin,
                        "Explain how to design an LRU Cache with O(1) get and put operations.",
                        "Combine a HashMap<Key, Node> for O(1) lookup with a Doubly Linked List to maintain recency order (move accessed node to head, evict tail)."),
                createQuestion(QuestionCategory.DSA, Difficulty.MEDIUM, "Flipkart", admin,
                        "When should you use BFS vs DFS on a Graph?",
                        "Use BFS for shortest path in unweighted graphs and level-order traversal. Use DFS for cycle detection, topological sort, connected components, and backtracking."),

                // HR
                createQuestion(QuestionCategory.HR, Difficulty.EASY, "All Companies", admin,
                        "Tell me about yourself.",
                        "Follow Present-Past-Future: current academic status & core skills, key projects/internships with measurable impact, and why you're excited about this role."),
                createQuestion(QuestionCategory.HR, Difficulty.EASY, "Amazon", admin,
                        "Describe a challenging team conflict and how you resolved it.",
                        "Use the STAR method (Situation, Task, Action, Result). Focus on active listening, objective data, and positive outcome."),
                createQuestion(QuestionCategory.HR, Difficulty.EASY, "TCS Digital", admin,
                        "What are your greatest strengths and one area you are improving?",
                        "Pick a genuine strength backed by a project example, and a real improvement area along with concrete steps you are taking to grow.")
        );
        questionRepository.saveAll(questions);

        // 5. Seed Sample Bookmarks
        Bookmark b1 = new Bookmark();
        b1.setUser(aarav);
        b1.setExperience(exp1);
        Bookmark b2 = new Bookmark();
        b2.setUser(aarav);
        b2.setExperience(exp6);
        bookmarkRepository.saveAll(List.of(b1, b2));

        // 6. Seed Sample Feedback
        Feedback f1 = new Feedback();
        f1.setUser(aarav);
        f1.setExperience(exp1);
        f1.setRating(5);
        f1.setComment("Super clear breakdown of the Bar Raiser and coding rounds. Helped me structure my Leadership Principles prep!");
        f1.setCategory("EXPERIENCE_REVIEW");

        Feedback f2 = new Feedback();
        f2.setUser(priya);
        f2.setExperience(exp3);
        f2.setRating(5);
        f2.setComment("Great tip about practicing console OOP apps for Zoho's round 3!");
        f2.setCategory("EXPERIENCE_REVIEW");

        feedbackRepository.saveAll(List.of(f1, f2));
    }

    private User createUser(String name, String email, String rawPassword, Role role,
                            String college, String branch, Integer gradYear, String bio) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        u.setCollege(college);
        u.setBranch(branch);
        u.setGraduationYear(gradYear);
        u.setBio(bio);
        return u;
    }

    private Company createCompany(String name, String industry, String website,
                                  String hq, String description, String color) {
        Company c = new Company();
        c.setName(name);
        c.setIndustry(industry);
        c.setWebsite(website);
        c.setHeadquarters(hq);
        c.setDescription(description);
        c.setLogoColor(color);
        return c;
    }

    private InterviewExperience createExperience(User user, Company company, String role,
                                                   LocalDate date, int rounds, Difficulty difficulty,
                                                   FinalResult result, String techQ, String codingQ,
                                                   String hrQ, String desc, String tips) {
        InterviewExperience e = new InterviewExperience();
        e.setUser(user);
        e.setCompany(company);
        e.setJobRole(role);
        e.setInterviewDate(date);
        e.setNumRounds(rounds);
        e.setDifficulty(difficulty);
        e.setFinalResult(result);
        e.setTechnicalQuestions(techQ);
        e.setCodingQuestions(codingQ);
        e.setHrQuestions(hrQ);
        e.setExperienceDescription(desc);
        e.setPreparationTips(tips);
        return e;
    }

    private InterviewQuestion createQuestion(QuestionCategory category, Difficulty difficulty,
                                             String companyTag, User createdBy,
                                             String text, String hint) {
        InterviewQuestion q = new InterviewQuestion();
        q.setCategory(category);
        q.setDifficulty(difficulty);
        q.setCompanyTag(companyTag);
        q.setCreatedBy(createdBy);
        q.setQuestionText(text);
        q.setAnswerHint(hint);
        return q;
    }
}
