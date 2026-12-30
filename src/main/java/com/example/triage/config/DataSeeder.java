package com.example.triage.config;

import com.example.triage.domain.Department;
import com.example.triage.domain.KnowledgeEntry;
import com.example.triage.domain.TriageRule;
import com.example.triage.domain.User;
import com.example.triage.repository.DepartmentRepository;
import com.example.triage.repository.KnowledgeEntryRepository;
import com.example.triage.repository.TriageRuleRepository;
import com.example.triage.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 首次启动时写入演示科室与分诊规则，库为空才初始化，避免重复数据。
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final TriageRuleRepository triageRuleRepository;
    private final KnowledgeEntryRepository knowledgeEntryRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.initial-admin-username:admin}")
    private String initialAdminUsername;

    @Value("${app.security.initial-admin-password:Admin@123456}")
    private String initialAdminPassword;

    public DataSeeder(DepartmentRepository departmentRepository,
                      TriageRuleRepository triageRuleRepository,
                      KnowledgeEntryRepository knowledgeEntryRepository,
                      UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.departmentRepository = departmentRepository;
        this.triageRuleRepository = triageRuleRepository;
        this.knowledgeEntryRepository = knowledgeEntryRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (departmentRepository.count() == 0) {
            departmentRepository.saveAll(List.of(
                    dept("RESP", "呼吸内科"),
                    dept("GI", "消化内科"),
                    dept("CARDIO", "心血管内科"),
                    dept("DERM", "皮肤科"),
                    dept("ORTHO", "骨科"),
                    dept("ENT", "耳鼻喉科"),
                    dept("NEURO", "神经内科"),
                    dept("ENDO", "内分泌科"),
                    dept("PED", "儿科")
            ));
        }
        if (triageRuleRepository.count() == 0) {
            triageRuleRepository.saveAll(List.of(
                    rule("RESP", "咳嗽,咳痰,发热,咽痛,流鼻涕,鼻塞,打喷嚏,胸闷,气喘,哮喘,呼吸困难", 1),
                    rule("GI", "腹痛,腹胀,腹泻,恶心,呕吐,反酸,烧心,便血,便秘,胃痛,食欲不振", 1),
                    rule("CARDIO", "胸痛,心悸,心慌,气短,头晕,高血压,水肿,乏力", 1),
                    rule("DERM", "皮疹,瘙痒,红肿,脱发,湿疹,荨麻疹,痘痘,皮肤干燥,水疱", 1),
                    rule("ORTHO", "腰痛,腿痛,关节痛,骨折,扭伤,颈椎,腰椎,肩痛,膝盖痛,活动受限", 1),
                    rule("ENT", "耳鸣,耳痛,听力下降,鼻塞,流鼻涕,打喷嚏,咽喉痛,声音嘶哑,扁桃体", 1),
                    rule("NEURO", "头痛,偏头痛,眩晕,手麻,脚麻,面瘫,抽搐,失眠,记忆力下降", 1),
                    rule("ENDO", "多饮,多尿,消瘦,肥胖,甲亢,甲减,血糖,口渴,易怒", 1),
                    rule("PED", "儿童,小孩,宝宝,婴儿,发烧,咳嗽,腹泻", 1)
            ));
        }
        if (knowledgeEntryRepository.count() == 0) {
            knowledgeEntryRepository.saveAll(List.of(
                    knowledge("咳嗽 3 天，伴咽痛、发热，有过敏性鼻炎史，对青霉素过敏",
                            "咳嗽伴咽痛、发热", "咳嗽 3 天，伴咽痛、发热", "3 天",
                            "过敏性鼻炎", "青霉素过敏", "呼吸内科"),
                    knowledge("上腹部疼痛 1 周，反酸、烧心，饭后加重",
                            "上腹痛伴反酸烧心", "上腹部疼痛 1 周，反酸、烧心，饭后加重", "1 周",
                            "未提及", "未提及", "消化内科"),
                    knowledge("胸痛 2 小时，伴胸闷、心悸、出汗",
                            "胸痛伴胸闷心悸", "胸痛 2 小时，伴胸闷、心悸、出汗", "2 小时",
                            "未提及", "未提及", "心血管内科"),
                    knowledge("全身皮疹伴瘙痒 2 天，无发热",
                            "皮疹伴瘙痒", "全身皮疹伴瘙痒 2 天，无发热", "2 天",
                            "未提及", "未提及", "皮肤科")
            ));
        }
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername(initialAdminUsername);
            admin.setPassword(passwordEncoder.encode(initialAdminPassword));
            admin.setDisplayName("系统管理员");
            admin.setRole("ADMIN");
            admin.setEnabled(true);
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
        }
    }

    private Department dept(String code, String name) {
        Department d = new Department();
        d.setCode(code);
        d.setName(name);
        d.setEnabled(true);
        return d;
    }

    private TriageRule rule(String departmentCode, String keywords, int weight) {
        TriageRule r = new TriageRule();
        r.setDepartmentCode(departmentCode);
        r.setKeywords(keywords);
        r.setWeight(weight);
        r.setEnabled(true);
        return r;
    }

    private KnowledgeEntry knowledge(String symptomText, String mainComplaint, String presentIllness,
                                     String duration, String pastHistory, String allergyHistory,
                                     String department) {
        KnowledgeEntry entry = new KnowledgeEntry();
        entry.setSymptomText(symptomText);
        entry.setMainComplaint(mainComplaint);
        entry.setPresentIllness(presentIllness);
        entry.setDuration(duration);
        entry.setPastHistory(pastHistory);
        entry.setAllergyHistory(allergyHistory);
        entry.setDepartment(department);
        entry.setSource("系统预置");
        entry.setCreatedAt(LocalDateTime.now());
        return entry;
    }
}
