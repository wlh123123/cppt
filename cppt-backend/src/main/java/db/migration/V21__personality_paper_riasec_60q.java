package db.migration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V21__personality_paper_riasec_60q extends BaseJavaMigration {
  private static final String PAPER_ID = "paper-personality-001";
  private static final String ASSESSMENT_ID = "a-personality-001";

  private static final String[] OPTION_KEYS = new String[]{"A", "B", "C", "D", "E"};
  private static final String[] OPTION_TEXTS = new String[]{"非常不符合", "比较不符合", "一般", "比较符合", "非常符合"};

  private static final String[] DIMS = new String[]{
      "S","R","E","A","C","I","C","I","A","A","E","S","R","R","S","E","A","C","C","I","I","R","R","E","E","S","S","E","C","I","I","A","A","A","E","R","S","E","C","C","C","I","R","R","S","E","R","R","R","A","C","S","S","A","I","I","C","I","S","E"
  };

  private static final String[] STEMS = new String[]{
      "在团队项目中，我能够根据优先级灵活调整工作，并快速响应队友的需求。",
      "我擅长独立操作专业工具和设备，并能自主完成技术性的建造或修理任务。",
      "在团队决策时，我倾向于主动分享见解，并通过说服他人来推动项目进展。",
      "我热衷于通过视觉、听觉或叙事等创意形式，向观众传达独特的思想和情感。",
      "在提交重要文档或成果前，我习惯反复校对对细节，确保流程的一致性与严谨性。",
      "我享受在复杂问题中寻找底层逻辑的过程，并习惯通过深度思考来获得闭环。",
      "我习惯通过系统化的方式（如清单或记账）精准管理每一笔资源流向与细节。",
      "我更倾向于从事涉及算法、理论构建或战略分析等高认知负荷的挑战任务。",
      "我热衷于通过独特的创意表达，将抽象的想法转化为富有美感和情感的作品。",
      "我乐于通过作品表达独特的个人视角，认为艺术创作是传递情感和思想的最纯粹方式。",
      "我勇于探索未知的业务领域，并愿意在充满不确定性的市场中博取高收益。",
      "通过与他人深度沟通和互动，我能获得比独自工作更充沛的精神能量与灵感。",
      "我习惯在启动技术性任务前设计详尽的SOP，以确保实操过程精准无误。",
      "我享受拆解并修复智能设备或机械装置带来的快感，并乐于研究其构造原理。",
      "我热衷于建立并维护跨行业的人脉网络，并擅长在社交场合中发现合作契机。",
      "我追求具有挑战性、高增长潜力的职场赛道，并愿意为高回报承担相应压力。",
      "我对色彩、声音、律动等美学元素具备敏锐的洞察力，能产生深度的感性共鸣。",
      "在正式执行任务前，我会严格对照标准流程和规范清单，确保每个环节都准确无误。",
      "我重视组织的层级与汇报机制，倾向于在既定规则和授权范围内高效执行任务。",
      "我更倾向于那些需要通过逻辑推理、数据计算或博弈分析来取胜的高难度任务。",
      "我具备极强的抗干扰能力，能长时间沉浸在枯燥的实验、数据或代码钻研中。",
      "我乐于通过代码编写、3D建模或物理组装，将抽象的想法具象化为实物产出。",
      "在处理物理硬件或实操任务时，我能表现出良好的手眼协同力与技术熟练度。",
      "面对陌生的商业场合或访谈对象，我能迅速建立话题并营造良好的沟通氛围。",
      "在利益博弈场景下，我能坚定捍卫自身目标，并运用说服策略达成共赢结果。",
      "我天生具备亲和力，能快速融入各种同质化或异质化的兴趣社群。",
      "我对他人的处境和公共议题有敏锐的感知，并乐于通过行动去活化社会现状。",
      "在创业或项目推进过程中，面对资源匮乏或市场低迷，我能主动制定策略并说服团队坚定执行。",
      "面对高压或突发状况，我能保持情绪中性，并冷静地按照标准操作流程处理工作。",
      "我倾向于在安静、无干扰的独立空间内进行深度思考，以追求最高的研究质量。",
      "我希望通过自己的系统研究或技术突破，为行业乃至人类贡献底层的科学价值。",
      "与逻辑推导相比，我更倾向于被富有情感温度、非线性和想象力的叙事所打动。",
      "我天生具备反传统精神，不盲从权威，坚持通过独特的视角和方案来打破常规。",
      "我擅长打破现实框架进行发散性思考，常能从跨界联想中获得意想不到的灵感。",
      "面对团队瓶颈，我习惯主动输出针对性的策略方案，并引导团队达成共识。",
      "我擅长使用各种专业级硬件工具、软件组件或物理设备来完成具体的建造任务。",
      "我能敏锐洞察他人的职场困境或心理压力，并愿意投入时间提供支持与辅导。",
      "我更倾向于那种成败由自身决策决定、且具有显著物质或荣誉反馈的竞争项目。",
      "我在标准化的工作流程中能保持高效产出，并认为规范化是提升质量的核心。",
      "我更倾向于在某一特定细分赛道长期深耕，通过持续积累成果成为该领域的流程专家。",
      "我具备极强的时间预判能力，习惯在交付计划中预留缓冲，确保准时产出。",
      "我对前沿技术、天文学或生命科学等领域充满好奇，并习惯持续自我驱动学习。",
      "我追求那种能直接产生物理价值或技术产出的职业，并以此作为核心成就感。",
      "我对操控大型智能机械、无人机或自动化生产线表现出浓厚的兴趣。",
      "我天生具备强大的换位思考能力，能够感同身受地体察他人的难处。",
      "与处理静态信息相比，我更享受通过说服和谈判来推动商业决策，并从中获得成就感。",
      "我对探索机械底层的构造逻辑充满热忱，并乐于研究软硬件结合的运行原理。",
      "我热衷于通过反向拆解还原事物的底层原理，并从中寻求优化和改进的机会。",
      "面对复杂的机械故障或技术问题，我总能通过实操经验和工具找到有效的解决方案。",
      "我在摄影、平面设计、文字创作或多媒体剪辑等领域具备天然的敏感度与动手欲。",
      "我具备强迫性的整理习惯，擅长将混乱的信息流转化为有序的数据资产与流程。",
      "我享受在赋能他人成长的过程中，我热衷于将复杂的知识通俗化，并在社交互动中获得价值感。",
      "在社交互动中，我能精准捕捉对方的潜台词，并能引导对话朝着有利方向发展。",
      "我能深刻理解作品背后的艺术动机，并容易被具有人文关怀的内容深深打动。",
      "我对处理复杂的数字和通过定量模型得到结果的学习过程中，我感到兴奋。",
      "我享受在孤寂的研究环境中沉淀思维，能耐受枯燥的实验过程以获取真理发现。",
      "我能严格按照既定的规章制度和工作流程执行任务，确保每个细节都符合标准要求。",
      "面对未知的技术盲区或逻辑死结，我能表现出顽强的探索精神，绝不轻言放弃。",
      "团队成员认为我是“做主的后盾”，我习惯通过利他行为来维护组织的长远利益。",
      "我热衷于领导团队、优化资源配置，通过影响和决策来推动组织目标的达成。"
  };

  @Override
  public void migrate(Context context) throws Exception {
    if (STEMS.length != DIMS.length) {
      throw new IllegalStateException("personality stems/dims length mismatch");
    }
    Connection conn = context.getConnection();
    ObjectMapper om = new ObjectMapper();

    ArrayNode opts = om.createArrayNode();
    for (int i = 0; i < OPTION_KEYS.length; i++) {
      ObjectNode o = om.createObjectNode();
      o.put("k", OPTION_KEYS[i]);
      o.put("t", OPTION_TEXTS[i]);
      opts.add(o);
    }

    ArrayNode questions = om.createArrayNode();
    for (int i = 0; i < STEMS.length; i++) {
      String qid = "p-" + (i + 1);
      ObjectNode q = om.createObjectNode();
      q.put("id", qid);
      q.put("type", "single");
      q.put("stem", STEMS[i]);
      q.put("score", "1");
      q.set("options", opts);
      q.put("hollandDim", DIMS[i]);
      questions.add(q);
    }

    ObjectNode content = om.createObjectNode();
    content.put("id", PAPER_ID);
    content.put("name", "霍兰德性格测评试卷（60题）");
    content.set("questions", questions);

    ObjectNode marking = om.createObjectNode();
    marking.put("paperId", PAPER_ID);
    marking.set("questions", questions.deepCopy());
    marking.set("abilities", om.createObjectNode());

    String contentJson = om.writeValueAsString(content);
    String markingJson = om.writeValueAsString(marking);

    try (PreparedStatement ps = conn.prepareStatement(
        "INSERT INTO paper (id,name,type,status,content_json,marking_json,group_id,folder_id) "
            + "VALUES (?,?,?,?,?,?,?,?) "
            + "ON DUPLICATE KEY UPDATE "
            + "name=VALUES(name),type=VALUES(type),status=VALUES(status),"
            + "content_json=VALUES(content_json),marking_json=VALUES(marking_json),"
            + "group_id=VALUES(group_id),folder_id=VALUES(folder_id)"
    )) {
      ps.setString(1, PAPER_ID);
      ps.setString(2, "霍兰德性格测评试卷（60题）");
      ps.setString(3, "evaluation");
      ps.setString(4, "published");
      ps.setString(5, contentJson);
      ps.setString(6, markingJson);
      ps.setLong(7, 999999L);
      ps.setString(8, null);
      ps.executeUpdate();
    }

    ObjectNode stats = om.createObjectNode();
    stats.put("scoreStatus", "published");
    stats.put("attemptStrategy", "last");
    stats.put("maxAttempts", 1);
    stats.put("durationMin", 15);
    stats.put("passPercent", 0);

    try (PreparedStatement ps = conn.prepareStatement(
        "INSERT INTO assessment (id,name,type,required,scope,status,test_type,test_id,test_name,start_at,end_at,need_marking,participants_json,stats_json) "
            + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?) "
            + "ON DUPLICATE KEY UPDATE "
            + "name=VALUES(name),type=VALUES(type),required=VALUES(required),scope=VALUES(scope),status=VALUES(status),"
            + "test_type=VALUES(test_type),test_id=VALUES(test_id),test_name=VALUES(test_name),"
            + "start_at=VALUES(start_at),end_at=VALUES(end_at),need_marking=VALUES(need_marking),"
            + "participants_json=VALUES(participants_json),stats_json=VALUES(stats_json)"
    )) {
      ps.setString(1, ASSESSMENT_ID);
      ps.setString(2, "霍兰德职业兴趣测评（RIASEC）");
      ps.setString(3, "personality");
      ps.setInt(4, 0);
      ps.setString(5, "class");
      ps.setString(6, "not_started");
      ps.setString(7, "paper");
      ps.setString(8, PAPER_ID);
      ps.setString(9, "霍兰德性格测评");
      ps.setObject(10, null);
      ps.setObject(11, null);
      ps.setInt(12, 0);
      ps.setString(13, null);
      ps.setString(14, om.writeValueAsString(stats));
      ps.executeUpdate();
    }
  }
}

