package com.manhhiepxyz.englishlearning.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.manhhiepxyz.englishlearning.dto.question.request.CreateMultipleChoiceDTO;
import com.manhhiepxyz.englishlearning.entity.grammar.GrammarLesson;
import com.manhhiepxyz.englishlearning.entity.listening.ListeningLesson;
import com.manhhiepxyz.englishlearning.entity.question.Question;
import com.manhhiepxyz.englishlearning.entity.reading.ReadingLesson;
import com.manhhiepxyz.englishlearning.entity.topic.Topic;
import com.manhhiepxyz.englishlearning.enums.EnglishLevel;
import com.manhhiepxyz.englishlearning.enums.LessonType;
import com.manhhiepxyz.englishlearning.enums.ModuleType;
import com.manhhiepxyz.englishlearning.enums.ParentType;
import com.manhhiepxyz.englishlearning.enums.QuestionType;
import com.manhhiepxyz.englishlearning.repository.grammar.GrammarLessonRepository;
import com.manhhiepxyz.englishlearning.repository.listening.ListeningLessonRepository;
import com.manhhiepxyz.englishlearning.repository.question.QuestionRepository;
import com.manhhiepxyz.englishlearning.repository.reading.ReadingLessonRepository;
import com.manhhiepxyz.englishlearning.repository.topic.TopicRepository;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class LevelAssessmentSeeder implements CommandLineRunner {

    private static final String AUDIO_URL = "https://onlinetestcase.com/wp-content/uploads/2023/06/100-KB-MP3.mp3";

    private final TopicRepository topicRepository;
    private final GrammarLessonRepository grammarLessonRepository;
    private final ReadingLessonRepository readingLessonRepository;
    private final ListeningLessonRepository listeningLessonRepository;
    private final QuestionRepository questionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Checking level assessment standard data...");

        for (EnglishLevel level : EnglishLevel.values()) {
            seedLevelAssessment(ModuleType.GRAMMAR, level);
            seedLevelAssessment(ModuleType.READING, level);
            seedLevelAssessment(ModuleType.LISTENING, level);
        }
    }

    private void seedLevelAssessment(ModuleType moduleType, EnglishLevel level) {
        // Kiểm tra bằng flag isAssessment=true thay vì method cũ
        List<Long> existing = topicRepository.findAssessmentTopicIdsByModuleTypeAndLevelRequired(moduleType, level);
        if (!existing.isEmpty()) {
            return;
        }

        Topic topic = topicRepository.save(Topic.builder()
                .name("Level Assessment - " + moduleType.name() + " - " + level.name())
                .description("Assessment topic cho " + moduleType.name() + " level " + level.name())
                .moduleType(moduleType)
                .levelRequired(level)
                .orderIndex(1)        // orderIndex=1 trong nhóm assessment riêng
                .isActive(true)       // active để user có thể dùng
                .isAssessment(true)   // đánh dấu là assessment topic
                .build());

        switch (moduleType) {
            case GRAMMAR -> seedGrammarLesson(topic, level);
            case READING -> seedReadingLesson(topic, level);
            case LISTENING -> seedListeningLesson(topic, level);
            default -> throw new IllegalStateException("Unsupported assessment module: " + moduleType);
        }

        log.info("Created level assessment data for {} {}", moduleType, level);
    }

    private void seedGrammarLesson(Topic topic, EnglishLevel level) {
        GrammarLesson lesson = grammarLessonRepository.save(GrammarLesson.builder()
                .topic(topic)
                .title("Grammar Assessment " + level.name())
                .content("Grammar self-assessment for level " + level.name())
                .lessonType(LessonType.PRACTICE)
                .orderIndex(1)
                .timeLimitSeconds(1200)
                .build());
        saveMultipleChoiceQuestions(ParentType.GRAMMAR, lesson.getId(), grammarQuestions(level));
    }

    private void seedReadingLesson(Topic topic, EnglishLevel level) {
        ReadingPassage passage = readingPassage(level);
        ReadingLesson lesson = readingLessonRepository.save(ReadingLesson.builder()
                .topic(topic)
                .title(passage.title())
                .content(passage.content())
                .contentTranslation(passage.translation())
                .orderIndex(1)
                .timeLimitSeconds(1200)
                .build());
        saveMultipleChoiceQuestions(ParentType.READING, lesson.getId(), passage.questions());
    }

    private void seedListeningLesson(Topic topic, EnglishLevel level) {
        ListeningScript script = listeningScript(level);
        ListeningLesson lesson = listeningLessonRepository.save(ListeningLesson.builder()
                .topic(topic)
                .title(script.title())
                .audioUrl(AUDIO_URL)
                .transcript(script.transcript())
                .transcriptTranslation(script.translation())
                .orderIndex(1)
                .timeLimitSeconds(1200)
                .build());
        saveMultipleChoiceQuestions(ParentType.LISTENING, lesson.getId(), script.questions());
    }

    private List<MultipleChoiceQ> grammarQuestions(EnglishLevel level) {
        return switch (level) {
            case A1 -> List.of(
                    q("I ___ a student.", 0, "am", "is", "are", "be"),
                    q("She ___ in Hanoi.", 1, "live", "lives", "living", "lived"),
                    q("They ___ soccer every weekend.", 2, "plays", "is playing", "play", "played"),
                    q("We have English class ___ Monday.", 3, "in", "at", "for", "on"),
                    q("There ___ two books on the table.", 1, "is", "are", "was", "be"),
                    q("My brother can ___ very fast.", 2, "to run", "runs", "run", "running"),
                    q("___ you like coffee?", 0, "Do", "Does", "Are", "Have"),
                    q("This is ___ apple.", 1, "a", "an", "the", "some"),
                    q("She is ___ than me.", 3, "tall", "more tall", "tallest", "taller"),
                    q("I usually ___ up at 6 a.m.", 2, "am getting", "got", "get", "gets"));
            case A2 -> List.of(
                    q("I ___ to the market yesterday.", 2, "go", "gone", "went", "going"),
                    q("She has lived here ___ 2020.", 1, "for", "since", "from", "during"),
                    q("If you heat water, it ___ .", 3, "boiled", "boil", "boiling", "boils"),
                    q("We ___ dinner when the phone rang.", 0, "were having", "had", "have", "are having"),
                    q("This bag is ___ expensive than that one.", 2, "most", "too", "less", "more"),
                    q("He is interested ___ learning Japanese.", 1, "on", "in", "at", "for"),
                    q("How long ___ you known her?", 3, "did", "do", "are", "have"),
                    q("You ___ smoke in the library.", 0, "mustn't", "don't have", "should", "can"),
                    q("The train arrives ___ 8:30.", 1, "in", "at", "on", "for"),
                    q("I need a pen ___ writes smoothly.", 2, "who", "where", "that", "what"));
            case B1 -> List.of(
                    q("If I had more free time, I ___ a musical instrument.", 2, "learn", "will learn", "would learn", "learned"),
                    q("She asked me where I ___ the book.", 1, "buy", "had bought", "will buy", "am buying"),
                    q("I am not used to ___ in such a noisy office.", 0, "working", "work", "have worked", "worked"),
                    q("The project was delayed ___ a shortage of materials.", 3, "although", "because", "because of being", "because of"),
                    q("By the time we arrived, the film ___ .", 1, "started", "had started", "has started", "was starting"),
                    q("He apologized ___ being late to the meeting.", 2, "to", "with", "for", "about"),
                    q("This is the first time I ___ such a complex problem.", 0, "have faced", "faced", "face", "am facing"),
                    q("Neither the manager nor the staff ___ ready for the change.", 3, "was", "be", "have", "were"),
                    q("If you want to improve, you need to keep ___ every day.", 1, "to practice", "practicing", "practice", "practiced"),
                    q("The company, ___ was founded in 2010, now exports worldwide.", 2, "that", "where", "which", "what"));
            case B2 -> List.of(
                    q("By next month, the team ___ the full report.", 2, "finishes", "finished", "will have completed", "has completed"),
                    q("Hardly ___ the office when the alarm started ringing.", 1, "I had left", "had I left", "left I", "did I leave"),
                    q("She would rather ___ the issue privately than argue in public.", 3, "to discuss", "discussing", "discussed", "discuss"),
                    q("No sooner ___ the presentation than the investors asked questions.", 0, "had he finished", "he had finished", "did he finish", "he finished"),
                    q("The proposal needs ___ before Friday if we want approval.", 2, "submit", "submitting", "to be submitted", "submitted"),
                    q("I wish the company ___ clearer instructions from the start.", 1, "gives", "had given", "has given", "would give"),
                    q("Despite ___ under pressure, she remained calm.", 0, "working", "to work", "worked", "having worked"),
                    q("The speaker went on ___ how the policy would affect small firms.", 3, "explain", "explained", "to explaining", "to explain"),
                    q("Only after reviewing the evidence ___ the mistake.", 1, "we noticed", "did we notice", "we did notice", "noticed we"),
                    q("The article raises questions about whether growth can be sustained ___ .", 2, "long term", "long-termed", "in the long term", "for long term"));
            case C1 -> List.of(
                    q("Little ___ that the merger would reshape the whole sector.", 2, "the analysts expected", "did the analysts expect", "had the analysts expected", "the analysts had expected"),
                    q("Had it not been for her intervention, the plan ___ completely.", 0, "might have collapsed", "would collapse", "collapsed", "might collapse"),
                    q("The committee insisted that every applicant ___ supporting documents.", 1, "submits", "submit", "submitted", "will submit"),
                    q("Scarcely ___ the implications when the market reacted.", 3, "investors understood", "did investors understand", "investors had understood", "had investors understood"),
                    q("He is reputed ___ one of the most persuasive negotiators in the region.", 2, "being", "to being", "to be", "be"),
                    q("The report is couched in such technical language that few readers can ___ its main point.", 0, "grasp", "grasping", "to grasp", "grasped"),
                    q("Were the policy to fail, the minister would find it difficult to ___ public trust.", 1, "restore", "regain", "recovering", "retain to"),
                    q("What the board found unacceptable was not the delay itself, but the manner in which it ___ .", 3, "communicates", "has communicated", "would communicate", "was communicated"),
                    q("Not until the figures were audited ___ the scale of the deficit.", 1, "they realized", "did they realize", "had they realized", "they had realized"),
                    q("The lecturer's argument, while controversial, was sufficiently nuanced to merit serious ___ .", 2, "consider", "considered", "consideration", "considering"));
            case C2 -> List.of(
                    q("So intricate ___ that even seasoned jurists struggled to interpret it consistently.", 0, "was the legislation", "the legislation was", "had the legislation been", "the legislation had been"),
                    q("Were one ___ the proposal charitably, one might still question its feasibility.", 3, "viewed", "to view", "view", "to view"),
                    q("The novel's final chapter lends itself ___ a multiplicity of competing readings.", 1, "for", "to", "with", "into"),
                    q("Rarely in modern diplomacy ___ such a carefully calibrated concession.", 2, "we witness", "did we witness", "have we witnessed", "we have witnessed"),
                    q("The claim is tenable only insofar as it ___ within a tightly defined context.", 0, "is situated", "situates", "has situated", "situating"),
                    q("Notwithstanding the data's apparent clarity, the conclusion remains ___ to revision.", 1, "amenable", "open", "susceptible", "liable"),
                    q("Had the testimony been less equivocal, the verdict might not have been so fiercely ___ .", 3, "contesting", "contest", "contestedly", "contested"),
                    q("The philosopher's prose, dense though it is, rewards those prepared to ___ its conceptual rigour.", 2, "persevere", "untangle", "engage with", "make up"),
                    q("What undermined the theory was not a single anomaly, but the cumulative weight of seemingly minor ___ .", 1, "deviants", "discrepancies", "digressions", "detours"),
                    q("If the manuscript is authentic, it would constitute evidence of a tradition previously thought to have been ___ .", 0, "apocryphal", "derivative", "redundant", "procedural"));
        };
    }

    private ReadingPassage readingPassage(EnglishLevel level) {
        return switch (level) {
            case A1 -> new ReadingPassage(
                    "A1 Reading: Anna's Day",
                    "Anna gets up at six o'clock every morning. She eats bread and drinks milk for breakfast. Then she walks to school with her friend Linh. After school, Anna helps her mother cook dinner and does her homework in the evening.",
                    "Anna thức dậy lúc sáu giờ mỗi sáng. Cô ấy ăn bánh mì và uống sữa vào bữa sáng. Sau đó cô ấy đi bộ đến trường với bạn Linh. Sau giờ học, Anna giúp mẹ nấu bữa tối và làm bài tập vào buổi tối.",
                    List.of(
                            q("What time does Anna get up?", 2, "At five", "At half past five", "At six", "At seven"),
                            q("What does she drink for breakfast?", 1, "Juice", "Milk", "Tea", "Coffee"),
                            q("How does Anna go to school?", 3, "By bus", "By bike", "By car", "On foot"),
                            q("Who goes with Anna to school?", 0, "Linh", "Her brother", "Her mother", "No one"),
                            q("What does Anna do after school?", 2, "Plays football", "Watches TV", "Helps cook dinner", "Sleeps"),
                            q("When does Anna do her homework?", 1, "At noon", "In the evening", "Before breakfast", "At school"),
                            q("What is the text mainly about?", 3, "A holiday", "A classroom", "A market", "Anna's daily routine")));
            case A2 -> new ReadingPassage(
                    "A2 Reading: Weekend Market",
                    "Every Saturday, a small market opens near Minh's apartment. Farmers bring fresh vegetables, fruit, and flowers. Minh likes the market because the food is cheaper than in the supermarket, and he can talk to the people who grow it. Last weekend, he bought tomatoes, oranges, and some yellow roses for his grandmother.",
                    "Mỗi thứ Bảy, một khu chợ nhỏ mở gần căn hộ của Minh. Những người nông dân mang đến rau tươi, trái cây và hoa. Minh thích khu chợ vì thực phẩm rẻ hơn siêu thị và cậu có thể nói chuyện với những người trồng chúng. Cuối tuần trước, cậu mua cà chua, cam và vài bông hồng vàng cho bà.",
                    List.of(
                            q("When does the market open?", 0, "Every Saturday", "Every Sunday", "Every Friday", "Every day"),
                            q("Who sells products at the market?", 2, "Teachers", "Students", "Farmers", "Drivers"),
                            q("Why does Minh like the market?", 1, "It is very quiet", "The food is cheaper", "It opens late", "It is indoors"),
                            q("What can Minh do there besides shopping?", 3, "Watch films", "Park his bike", "Drink coffee", "Talk to the growers"),
                            q("What did Minh buy for his grandmother?", 2, "Apples", "Bread", "Yellow roses", "Carrots"),
                            q("Which item is NOT mentioned?", 0, "Eggs", "Tomatoes", "Oranges", "Flowers"),
                            q("What is the best title for the passage?", 1, "A Busy Supermarket", "Minh's Saturday Market", "A Family Dinner", "Growing Flowers")));
            case B1 -> new ReadingPassage(
                    "B1 Reading: Remote Work Trial",
                    "A mid-sized software company recently tested a hybrid working policy for three months. Employees could choose to work from home two days a week. Managers were worried that communication might suffer, but the results were mostly positive. Staff reported fewer interruptions and lower travel costs, while team leaders noticed that meetings had become shorter and better prepared. However, some new employees said they found it harder to build relationships when they were away from the office too often.",
                    "Một công ty phần mềm cỡ vừa gần đây đã thử chính sách làm việc kết hợp trong ba tháng. Nhân viên có thể chọn làm ở nhà hai ngày mỗi tuần. Các quản lý lo rằng giao tiếp có thể bị ảnh hưởng, nhưng kết quả nhìn chung tích cực. Nhân viên cho biết ít bị gián đoạn hơn và giảm chi phí đi lại, trong khi trưởng nhóm nhận thấy các cuộc họp ngắn hơn và được chuẩn bị tốt hơn. Tuy vậy, một số nhân viên mới nói rằng họ khó xây dựng mối quan hệ hơn nếu ở xa văn phòng quá thường xuyên.",
                    List.of(
                            q("How long did the trial last?", 1, "Two weeks", "Three months", "Six months", "One year"),
                            q("What were managers initially concerned about?", 0, "Communication problems", "Higher salaries", "Late deliveries", "Office rent"),
                            q("Which benefit did employees mention?", 3, "More holidays", "Free lunches", "Longer meetings", "Lower travel costs"),
                            q("How did team leaders describe meetings?", 2, "More frequent", "Less useful", "Shorter and better prepared", "More formal"),
                            q("Who experienced a drawback?", 1, "Senior managers", "New employees", "Clients", "Interns only"),
                            q("What was harder for those employees?", 0, "Building relationships", "Using software", "Meeting deadlines", "Understanding policies"),
                            q("What is the writer's overall view of the trial?", 2, "Completely unsuccessful", "Too early to judge", "Mostly positive with some limits", "Worse than expected")));
            case B2 -> new ReadingPassage(
                    "B2 Reading: City Library Renewal",
                    "When the central library announced a major renovation, many residents feared that a familiar public space would be turned into a fashionable but less practical building. The final result, however, has surprised most critics. Quiet reading rooms were preserved, while new digital studios and community areas were added. Visitor numbers have increased sharply, especially among teenagers and freelance workers. The only continuing complaint concerns the booking system for study rooms, which users describe as unnecessarily complicated.",
                    "Khi thư viện trung tâm thông báo cải tạo lớn, nhiều cư dân lo rằng một không gian công cộng quen thuộc sẽ bị biến thành một tòa nhà thời thượng nhưng kém thực tế. Tuy nhiên, kết quả cuối cùng đã khiến hầu hết người chỉ trích ngạc nhiên. Các phòng đọc yên tĩnh được giữ lại, đồng thời thêm studio kỹ thuật số và khu sinh hoạt cộng đồng. Lượng khách tăng mạnh, đặc biệt là thanh thiếu niên và người làm tự do. Khiếu nại duy nhất còn tiếp diễn liên quan đến hệ thống đặt phòng học, thứ mà người dùng mô tả là quá phức tạp.",
                    List.of(
                            q("What did many residents fear before the renovation?", 2, "The library would close permanently", "Books would be removed", "The new building would be stylish but impractical", "The project would be cancelled"),
                            q("What happened to the quiet reading rooms?", 1, "They were reduced", "They were preserved", "They were moved outside", "They were replaced"),
                            q("Which new facilities were introduced?", 3, "A cinema and cafe", "A gym and pool", "Private offices", "Digital studios and community areas"),
                            q("Which groups are specifically mentioned as visiting more?", 0, "Teenagers and freelance workers", "Children and tourists", "Retired people and teachers", "Parents and doctors"),
                            q("What is still being criticized?", 2, "The entrance fee", "The opening hours", "The study-room booking system", "The internet speed"),
                            q("How do users describe that system?", 1, "Fast but expensive", "Unnecessarily complicated", "Old-fashioned but reliable", "Easy to use"),
                            q("What is the main point of the passage?", 0, "The renovation has been more successful than many expected", "Public libraries no longer matter", "Teenagers prefer digital spaces to books", "The city should spend less on culture")));
            case C1 -> new ReadingPassage(
                    "C1 Reading: Urban Farming Debate",
                    "Urban farming has often been presented as a straightforward solution to food insecurity, environmental damage, and social isolation. Yet the reality is more complex. While rooftop gardens and community plots can improve neighbourhood life and provide fresh produce, they seldom generate enough food to make a significant contribution to a city's overall needs. Their real value may lie elsewhere: they can shorten supply chains in a modest way, create educational opportunities, and encourage residents to think more critically about how food systems operate. The danger arises when policymakers treat such projects as substitutes for broader agricultural reform rather than as useful complements to it.",
                    "Nông nghiệp đô thị thường được mô tả như một giải pháp trực tiếp cho tình trạng thiếu an ninh lương thực, tổn hại môi trường và sự cô lập xã hội. Tuy nhiên thực tế phức tạp hơn. Dù các khu vườn trên mái nhà và khu trồng trọt cộng đồng có thể cải thiện đời sống khu dân cư và cung cấp thực phẩm tươi, chúng hiếm khi tạo ra đủ lương thực để đóng góp đáng kể cho nhu cầu tổng thể của một thành phố. Giá trị thực của chúng có thể nằm ở nơi khác: rút ngắn chuỗi cung ứng ở mức vừa phải, tạo cơ hội giáo dục và khuyến khích cư dân suy nghĩ phê phán hơn về hệ thống thực phẩm. Nguy cơ xuất hiện khi các nhà hoạch định chính sách coi các dự án này là sự thay thế cho cải cách nông nghiệp rộng hơn thay vì là phần bổ trợ hữu ích.",
                    List.of(
                            q("What misconception does the writer challenge?", 1, "Urban farming is too expensive", "Urban farming is a simple complete solution", "Cities dislike local food", "Food insecurity is exaggerated"),
                            q("What limitation of urban farming is mentioned?", 2, "It damages neighbourhood life", "It relies on imported seeds", "It cannot feed a whole city in a major way", "It is unpopular with residents"),
                            q("According to the passage, what may be its real value?", 3, "Replacing rural agriculture", "Generating large profits", "Reducing taxes", "Supporting education and awareness"),
                            q("What does the phrase 'useful complements' imply?", 0, "They should support wider reform rather than replace it", "They are more important than national policy", "They only work in wealthy districts", "They need no public funding"),
                            q("Which benefit is described as modest?", 1, "Creating educational opportunities", "Shortening supply chains", "Improving neighbourhood life", "Encouraging critical thinking"),
                            q("Who is warned in the final sentence?", 2, "Residents", "Teachers", "Policymakers", "Retailers"),
                            q("What is the writer's overall attitude?", 3, "Dismissive", "Overly enthusiastic", "Neutral and detached", "Supportive but cautious")));
            case C2 -> new ReadingPassage(
                    "C2 Reading: Historical Interpretation",
                    "Public arguments about history often proceed as if the archive were a warehouse of settled facts waiting only to be retrieved. Historians know otherwise. The archive is fragmentary, selective, and mediated by institutions that have long determined what was worth preserving in the first place. Interpretation therefore enters not only when evidence is analysed, but much earlier, when silence, omission, and imbalance are themselves treated as clues. This does not mean that historical truth is merely subjective. It means, rather, that responsible scholarship depends on recognising both the authority and the limits of documentary evidence. The most compelling accounts are often those that resist the temptation to offer a neat moral verdict on the past and instead foreground uncertainty without surrendering analytical rigour.",
                    "Các tranh luận công khai về lịch sử thường diễn ra như thể kho lưu trữ là một nhà kho chứa các sự thật đã được định đoạt, chỉ chờ được lấy ra. Các sử gia biết rằng không phải vậy. Kho lưu trữ là thứ rời rạc, có tính chọn lọc và được trung gian bởi những thiết chế vốn từ lâu quyết định điều gì đáng được lưu giữ ngay từ đầu. Vì vậy, việc diễn giải không chỉ xuất hiện khi bằng chứng được phân tích mà còn sớm hơn nhiều, khi sự im lặng, thiếu vắng và mất cân đối tự chúng được xem là manh mối. Điều này không có nghĩa chân lý lịch sử chỉ mang tính chủ quan. Thay vào đó, học thuật có trách nhiệm phụ thuộc vào việc thừa nhận cả quyền uy lẫn giới hạn của bằng chứng tư liệu. Những diễn giải thuyết phục nhất thường là những diễn giải chống lại cám dỗ đưa ra một phán quyết đạo đức gọn gàng về quá khứ, và thay vào đó làm nổi bật sự bất định mà không từ bỏ tính chặt chẽ phân tích.",
                    List.of(
                            q("What common assumption does the writer criticize?", 0, "That archives simply contain ready-made facts", "That historians ignore documents", "That institutions preserve everything", "That the past is morally irrelevant"),
                            q("Why is the archive described as selective?", 2, "Because historians dislike some sources", "Because many documents are forged", "Because institutions decide what to preserve", "Because it is digitised too slowly"),
                            q("According to the passage, when does interpretation begin?", 3, "Only after conclusions are written", "When historians disagree publicly", "After all evidence is complete", "Even when absences in the record are examined"),
                            q("What does the writer say historical truth is NOT?", 1, "Completely inaccessible", "Merely subjective", "Dependent on morality", "Found only in official records"),
                            q("What characterizes the most compelling accounts?", 2, "They avoid uncertainty entirely", "They provide clear moral lessons", "They acknowledge uncertainty while staying rigorous", "They focus on institutional power only"),
                            q("What is the function of 'rather' in paragraph four?", 0, "To clarify the writer's actual position", "To contradict the previous sentence completely", "To give an example", "To summarize the passage"),
                            q("What is the overall tone of the passage?", 3, "Casual and humorous", "Celebratory", "Defensive", "Analytical and nuanced")));
        };
    }

    private ListeningScript listeningScript(EnglishLevel level) {
        return switch (level) {
            case A1 -> new ListeningScript(
                    "A1 Listening: At the Cafe",
                    "Woman: Good morning. Can I have a sandwich and an orange juice, please? Man: Sure. Would you like chicken or cheese? Woman: Cheese, please. Man: Anything else? Woman: No, thank you.",
                    "Người phụ nữ: Chào buổi sáng. Cho tôi một cái bánh sandwich và một ly nước cam nhé? Người đàn ông: Vâng. Chị muốn gà hay phô mai? Người phụ nữ: Phô mai. Người đàn ông: Chị có dùng thêm gì nữa không? Người phụ nữ: Không, cảm ơn.",
                    List.of(
                            q("Where are the speakers?", 1, "At school", "At a cafe", "At a station", "At home"),
                            q("What drink does the woman want?", 2, "Tea", "Milk", "Orange juice", "Water"),
                            q("What two sandwich options are offered?", 0, "Chicken or cheese", "Beef or fish", "Chicken or egg", "Cheese or ham"),
                            q("Which sandwich does she choose?", 3, "Chicken", "Ham", "Egg", "Cheese"),
                            q("Does she order anything else?", 2, "Yes, a cake", "Yes, coffee", "No", "She doesn't know"),
                            q("What is the woman's first phrase?", 0, "Good morning", "Hello there", "Excuse me", "Good evening"),
                            q("What is the conversation mainly about?", 1, "Asking for directions", "Ordering food and drink", "Booking a table", "Meeting a friend")));
            case A2 -> new ListeningScript(
                    "A2 Listening: School Trip",
                    "Teacher: Listen carefully, everyone. The bus for our museum trip leaves at eight fifteen, not eight thirty. Please bring your student cards and a bottle of water. We will eat lunch in the park if the weather stays dry.",
                    "Giáo viên: Tất cả hãy nghe kỹ. Xe buýt cho chuyến đi bảo tàng của chúng ta rời đi lúc tám giờ mười lăm, không phải tám giờ ba mươi. Hãy mang theo thẻ học sinh và một chai nước. Chúng ta sẽ ăn trưa ở công viên nếu thời tiết vẫn khô ráo.",
                    List.of(
                            q("Where are the students going?", 2, "To the zoo", "To the beach", "To the museum", "To the cinema"),
                            q("What time does the bus leave?", 0, "8:15", "8:30", "7:45", "9:00"),
                            q("What should students bring?", 3, "Sports shoes only", "Umbrellas", "Lunch from home", "Student cards and water"),
                            q("Where will they eat lunch if the weather is good?", 1, "In the park", "In the park", "On the bus", "At school"),
                            q("What weather condition is mentioned?", 2, "Snow", "Wind", "Dry weather", "Heat"),
                            q("Who is speaking?", 0, "A teacher", "A driver", "A parent", "A student"),
                            q("What is the purpose of the message?", 1, "To cancel a class", "To give trip instructions", "To discuss homework", "To describe a museum")));
            case B1 -> new ListeningScript(
                    "B1 Listening: Training Session",
                    "Manager: Thanks for joining the training session. We originally planned to launch the new customer-service software next Monday, but the technical team asked for three extra days to fix two reporting issues. Please continue using the old system until Thursday afternoon. After that, each department will receive a short checklist and a support number in case anything goes wrong.",
                    "Quản lý: Cảm ơn mọi người đã tham gia buổi tập huấn. Ban đầu chúng ta dự định triển khai phần mềm chăm sóc khách hàng mới vào thứ Hai tới, nhưng đội kỹ thuật đã xin thêm ba ngày để sửa hai lỗi báo cáo. Hãy tiếp tục dùng hệ thống cũ cho tới chiều thứ Năm. Sau đó, mỗi bộ phận sẽ nhận một danh sách kiểm ngắn và số hỗ trợ phòng khi có sự cố.",
                    List.of(
                            q("What was supposed to happen next Monday?", 2, "A support call", "A sales meeting", "The new software launch", "A staff holiday"),
                            q("Why was the launch delayed?", 1, "The manager was absent", "The technical team needed more time", "The budget was cut", "Customers complained"),
                            q("How many issues are mentioned?", 0, "Two", "Three", "Four", "Five"),
                            q("Until when should staff use the old system?", 3, "Monday morning", "Wednesday evening", "Thursday morning", "Thursday afternoon"),
                            q("What will each department receive?", 2, "New computers", "A training video", "A checklist and support number", "A printed manual only"),
                            q("What is the talk mainly about?", 1, "A postponed software rollout", "A postponed software rollout", "Customer complaints", "Hiring new staff"),
                            q("What tone does the manager use?", 0, "Practical and informative", "Angry and impatient", "Very formal and distant", "Confused and uncertain")));
            case B2 -> new ListeningScript(
                    "B2 Listening: Radio Interview",
                    "Host: Many towns are trying to reduce traffic in their centres. Has the pilot scheme in Westford worked? Guest: In part, yes. Air quality has improved and more people are walking, but local shop owners say weekend sales have fallen because parking is less convenient. The council now plans to revise the scheme rather than abandon it, with shorter delivery restrictions and better signs to public car parks.",
                    "Người dẫn: Nhiều thị trấn đang cố giảm giao thông ở trung tâm. Chương trình thí điểm ở Westford có hiệu quả không? Khách mời: Một phần là có. Chất lượng không khí đã cải thiện và nhiều người đi bộ hơn, nhưng các chủ cửa hàng địa phương nói doanh số cuối tuần giảm vì việc đỗ xe kém thuận tiện hơn. Hội đồng hiện dự định điều chỉnh kế hoạch thay vì hủy bỏ, với thời gian hạn chế giao hàng ngắn hơn và biển chỉ dẫn tốt hơn đến các bãi đỗ xe công cộng.",
                    List.of(
                            q("What has improved according to the guest?", 1, "Public transport prices", "Air quality", "Shop profits", "Delivery speed"),
                            q("Who complains about the scheme?", 2, "Teachers", "Residents", "Local shop owners", "Drivers from other towns"),
                            q("What problem do they mention?", 0, "Parking is less convenient", "There are no buses", "Roads are unsafe", "Taxes increased"),
                            q("What will the council do next?", 3, "Cancel the scheme immediately", "Ignore the complaints", "Introduce parking charges", "Revise the scheme"),
                            q("Which change is proposed?", 1, "Longer delivery restrictions", "Better signs to public car parks", "More traffic lights", "Free fuel vouchers"),
                            q("What is the guest's overall view?", 2, "The scheme is a complete failure", "The scheme should be removed", "The scheme has benefits but needs adjustment", "The scheme is too expensive to continue"),
                            q("What kind of programme is this most likely to be?", 0, "A radio interview about local policy", "A driving lesson", "A weather report", "A travel advertisement")));
            case C1 -> new ListeningScript(
                    "C1 Listening: Conference Panel",
                    "Moderator: Some argue that automation will eliminate jobs on an unprecedented scale. Economist: That prediction is too blunt. Automation certainly displaces some tasks, but it also creates demand for new forms of work, particularly in maintenance, analysis, and training. The real challenge is not the existence of technology itself, but the speed of transition. If retraining systems are slow and fragmented, workers may face long periods of instability even when new opportunities eventually emerge.",
                    "Điều phối viên: Một số người cho rằng tự động hóa sẽ xóa bỏ việc làm ở quy mô chưa từng có. Nhà kinh tế: Dự đoán đó quá đơn giản. Tự động hóa chắc chắn thay thế một số nhiệm vụ, nhưng cũng tạo nhu cầu cho các dạng công việc mới, đặc biệt trong bảo trì, phân tích và đào tạo. Thách thức thực sự không phải là bản thân công nghệ, mà là tốc độ chuyển đổi. Nếu hệ thống đào tạo lại chậm và rời rạc, người lao động có thể phải đối mặt với thời kỳ bất ổn kéo dài ngay cả khi cơ hội mới cuối cùng xuất hiện.",
                    List.of(
                            q("How does the economist describe the prediction about job loss?", 1, "Accurate", "Too blunt", "Overly optimistic", "Irrelevant"),
                            q("What can automation also create?", 3, "Less competition", "Cheaper products only", "Shorter working hours", "Demand for new work"),
                            q("Which area is NOT mentioned as a source of new work?", 0, "Marketing", "Maintenance", "Analysis", "Training"),
                            q("According to the economist, what is the real challenge?", 2, "Lack of interest in technology", "High salaries", "The speed of transition", "Insufficient data"),
                            q("When might workers face instability?", 1, "If companies avoid automation", "If retraining systems are slow", "If wages rise quickly", "If analysis jobs disappear"),
                            q("What does 'fragmented' suggest about retraining systems?", 0, "They are poorly connected", "They are affordable", "They are too advanced", "They are temporary"),
                            q("What is the speaker's overall argument?", 2, "Automation is mostly harmful", "Technology should be stopped", "The effects depend on how societies manage change", "All jobs will soon disappear")));
            case C2 -> new ListeningScript(
                    "C2 Listening: Academic Lecture",
                    "Lecturer: Institutional memory is often invoked as though it were a stable repository of wisdom. In practice, however, it is unevenly distributed, selectively preserved, and sometimes strategically narrated. Organisations remember not only through documents and procedures but through habits, informal networks, and tacit assumptions. This matters because reforms regularly fail when leaders mistake visible structure for the entirety of institutional knowledge. What appears resistant to change may, in fact, be the residue of earlier adaptations whose rationale has been forgotten but whose effects persist.",
                    "Giảng viên: Trí nhớ thể chế thường được nhắc tới như thể nó là một kho lưu trữ tri thức ổn định. Tuy nhiên trong thực tế, nó được phân bổ không đồng đều, được lưu giữ có chọn lọc và đôi khi được kể lại một cách chiến lược. Các tổ chức ghi nhớ không chỉ thông qua tài liệu và quy trình mà còn qua thói quen, mạng lưới phi chính thức và những giả định ngầm. Điều này quan trọng vì các cuộc cải cách thường thất bại khi lãnh đạo nhầm cấu trúc hữu hình là toàn bộ tri thức thể chế. Những gì có vẻ chống lại thay đổi thực ra có thể là tàn dư của những lần thích nghi trước đó, mà lý do đã bị quên đi nhưng tác động vẫn còn.",
                    List.of(
                            q("What common belief about institutional memory is questioned?", 2, "That it is always written down", "That it belongs only to leaders", "That it is a stable store of wisdom", "That it disappears after reforms"),
                            q("How is institutional memory described in practice?", 1, "Simple and transparent", "Uneven and selectively preserved", "Entirely informal", "Purely strategic"),
                            q("Besides documents and procedures, what else carries memory?", 0, "Habits, informal networks, and tacit assumptions", "Buildings and budgets", "Only meetings and reports", "Customer surveys"),
                            q("Why do reforms often fail, according to the lecturer?", 3, "They move too slowly", "Staff reject all change", "They cost too much", "Leaders misunderstand where knowledge resides"),
                            q("What might apparent resistance to change actually be?", 2, "A sign of incompetence", "A deliberate protest", "The residue of earlier adaptations", "A lack of formal rules"),
                            q("What does 'residue' most nearly imply here?", 1, "A planned strategy", "Something left behind from before", "A legal obstacle", "A hidden leader"),
                            q("What is the lecturer's main purpose?", 0, "To complicate a simplified view of organisational memory", "To defend strict bureaucracy", "To reject all reform", "To explain how to archive documents")));
        };
    }

    private void saveMultipleChoiceQuestions(ParentType parentType, Long parentId, List<MultipleChoiceQ> questions) {
        int orderIndex = 1;
        for (MultipleChoiceQ q : questions) {
            Question question = new Question();
            question.setParentType(parentType);
            question.setParentId(parentId);
            question.setQuestionText(q.questionText());
            question.setQuestionType(QuestionType.MULTIPLE_CHOICE);
            question.setPoints(1);
            question.setOrderIndex(orderIndex++);

            CreateMultipleChoiceDTO data = new CreateMultipleChoiceDTO();
            data.setExplanation("Auto generated level assessment question");

            List<CreateMultipleChoiceDTO.OptionDTO> options = new ArrayList<>();
            for (int i = 0; i < q.options().size(); i++) {
                options.add(new CreateMultipleChoiceDTO.OptionDTO(
                        q.options().get(i),
                        i == q.correctIndex()));
            }

            data.setOptions(options);
            question.setData(data);
            questionRepository.save(question);
        }
    }

    private MultipleChoiceQ q(String questionText, int correctIndex, String... options) {
        return new MultipleChoiceQ(questionText, List.of(options), correctIndex);
    }

    private record MultipleChoiceQ(String questionText, List<String> options, int correctIndex) {
    }

    private record ReadingPassage(String title, String content, String translation, List<MultipleChoiceQ> questions) {
    }

    private record ListeningScript(String title, String transcript, String translation, List<MultipleChoiceQ> questions) {
    }
}
