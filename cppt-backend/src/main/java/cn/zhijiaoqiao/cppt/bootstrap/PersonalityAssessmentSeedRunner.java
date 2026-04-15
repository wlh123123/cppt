package cn.zhijiaoqiao.cppt.bootstrap;

import cn.zhijiaoqiao.cppt.domain.entity.AssessmentEntity;
import cn.zhijiaoqiao.cppt.domain.entity.PaperEntity;
import cn.zhijiaoqiao.cppt.mapper.AssessmentMapper;
import cn.zhijiaoqiao.cppt.mapper.PaperMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.LinkedHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PersonalityAssessmentSeedRunner implements ApplicationRunner {
  private final PaperMapper paperMapper;
  private final AssessmentMapper assessmentMapper;
  private final ObjectMapper objectMapper;

  @Value("${cppt.assessment.seed-personality:true}")
  private boolean seed;

  @Override
  public void run(ApplicationArguments args) {
    if (!seed) return;
    Long cnt = assessmentMapper.selectCount(Wrappers.lambdaQuery(AssessmentEntity.class).eq(AssessmentEntity::getType, "personality"));
    if (cnt != null && cnt > 0) return;

    String paperId = "paper-personality-001";
    PaperEntity existedPaper = paperMapper.selectById(paperId);
    if (existedPaper == null) {
      PaperEntity p = new PaperEntity();
      p.setId(paperId);
      p.setName("霍兰德性格测评试卷");
      p.setType("evaluation");
      p.setStatus("published");
      p.setGroupId(999999L);
      p.setFolderId(null);
      ObjectNode content = buildPaperContent();
      p.setContentJson(content.toString());
      p.setMarkingJson(buildMarkingPaper(content).toString());
      paperMapper.insert(p);
    }

    AssessmentEntity a = new AssessmentEntity();
    a.setId("a-personality-001");
    a.setName("霍兰德职业兴趣测评（RIASEC）");
    a.setType("personality");
    a.setRequired(0);
    a.setScope("class");
    a.setStatus("not_started");
    a.setTestType("paper");
    a.setTestId(paperId);
    a.setTestName("霍兰德性格测评");
    a.setNeedMarking(0);
    ObjectNode stats = objectMapper.createObjectNode();
    stats.put("scoreStatus", "published");
    stats.put("attemptStrategy", "last");
    stats.put("maxAttempts", 1);
    stats.put("durationMin", 8);
    stats.put("passPercent", 0);
    a.setStatsJson(stats.toString());
    assessmentMapper.insert(a);
  }

  private ObjectNode buildPaperContent() {
    ObjectNode paper = objectMapper.createObjectNode();
    paper.put("id", "paper-personality-001");
    paper.put("name", "霍兰德性格测评试卷");
    ArrayNode questions = objectMapper.createArrayNode();

    String[] stems = new String[] {
        "我更喜欢动手操作并看到直接成果。",
        "我喜欢分析问题并找到规律。",
        "我愿意用创意表达自己。",
        "我喜欢与人交流并提供帮助。",
        "我喜欢组织活动并推动事情发生。",
        "我做事更偏好按流程、按规则执行。",
        "面对新任务，我倾向于先尝试再优化。",
        "我喜欢阅读研究并持续学习。",
        "我喜欢审美设计与艺术创作。",
        "我愿意在团队中担任协调与沟通角色。",
        "我愿意承担责任并做决策。",
        "我更喜欢细致、稳定、可预期的工作内容。"
    };

    String[] optionTexts = new String[] {"非常符合", "比较符合", "一般", "不太符合", "完全不符合"};
    for (int i = 0; i < stems.length; i++) {
      ObjectNode q = objectMapper.createObjectNode();
      q.put("id", "p-" + (i + 1));
      q.put("type", "single");
      q.put("stem", stems[i]);
      q.put("score", "0");
      ArrayNode opts = objectMapper.createArrayNode();
      for (int j = 0; j < optionTexts.length; j++) {
        ObjectNode o = objectMapper.createObjectNode();
        o.put("k", String.valueOf((char) ('A' + j)));
        o.put("t", optionTexts[j]);
        opts.add(o);
      }
      q.set("options", opts);
      questions.add(q);
    }
    paper.set("questions", questions);
    return paper;
  }

  private ObjectNode buildMarkingPaper(ObjectNode paperContent) {
    ObjectNode mp = objectMapper.createObjectNode();
    mp.put("paperId", paperContent.path("id").asText(""));
    ArrayNode qs = objectMapper.createArrayNode();
    for (int i = 0; i < paperContent.path("questions").size(); i++) {
      ObjectNode src = (ObjectNode) paperContent.path("questions").get(i);
      ObjectNode q = objectMapper.createObjectNode();
      q.put("id", src.path("id").asText(""));
      q.put("type", src.path("type").asText(""));
      q.put("stem", src.path("stem").asText(""));
      q.set("options", src.get("options"));
      q.put("score", src.path("score").asText("0"));
      qs.add(q);
    }
    mp.set("questions", qs);
    mp.set("abilities", objectMapper.valueToTree(new LinkedHashMap<>()));
    return mp;
  }
}

