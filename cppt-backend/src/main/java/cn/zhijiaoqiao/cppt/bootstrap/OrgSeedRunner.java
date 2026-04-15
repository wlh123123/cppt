package cn.zhijiaoqiao.cppt.bootstrap;

import cn.zhijiaoqiao.cppt.domain.entity.OrgClassEntity;
import cn.zhijiaoqiao.cppt.domain.entity.OrgCollegeEntity;
import cn.zhijiaoqiao.cppt.domain.entity.OrgMajorEntity;
import cn.zhijiaoqiao.cppt.domain.entity.UserOrgProfileEntity;
import cn.zhijiaoqiao.cppt.mapper.OrgClassMapper;
import cn.zhijiaoqiao.cppt.mapper.OrgCollegeMapper;
import cn.zhijiaoqiao.cppt.mapper.OrgMajorMapper;
import cn.zhijiaoqiao.cppt.mapper.UserOrgProfileMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrgSeedRunner implements ApplicationRunner {
  private final OrgCollegeMapper collegeMapper;
  private final OrgMajorMapper majorMapper;
  private final OrgClassMapper classMapper;
  private final UserOrgProfileMapper profileMapper;

  @Value("${cppt.org.seed:true}")
  private boolean seed;

  @Override
  public void run(ApplicationArguments args) {
    if (!seed) return;
    Long cnt = collegeMapper.selectCount(Wrappers.lambdaQuery(OrgCollegeEntity.class));
    if (cnt != null && cnt > 0) return;

    OrgCollegeEntity college = new OrgCollegeEntity();
    college.setName("信息工程学院");
    collegeMapper.insert(college);

    OrgMajorEntity major = new OrgMajorEntity();
    major.setCollegeId(college.getId());
    major.setName("软件工程");
    majorMapper.insert(major);

    OrgClassEntity cls = new OrgClassEntity();
    cls.setMajorId(major.getId());
    cls.setName("软件 1 班");
    classMapper.insert(cls);

    UserOrgProfileEntity p = new UserOrgProfileEntity();
    p.setUsername("stu-001");
    p.setName("学生");
    p.setCode("20260001");
    p.setClassId(cls.getId());
    profileMapper.insert(p);
  }
}

