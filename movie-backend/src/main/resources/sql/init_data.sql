-- 电影资讯和购票系�?- 完整示例数据导入脚本
-- 使用方法：在Navicat中连接MySQL后，打开此脚本并执行

USE movie_system;

-- 清空现有数据（可选，如果需要重新导入）
-- SET FOREIGN_KEY_CHECKS = 0;
-- TRUNCATE TABLE refund;
-- TRUNCATE TABLE notice;
-- TRUNCATE TABLE `comment`;
-- TRUNCATE TABLE `order`;
-- TRUNCATE TABLE schedule;
-- TRUNCATE TABLE hall;
-- TRUNCATE TABLE cinema;
-- TRUNCATE TABLE movie;
-- TRUNCATE TABLE news;
-- TRUNCATE TABLE `user`;
-- SET FOREIGN_KEY_CHECKS = 1;

-- ==================== 用户数据 ====================
-- 密码统一�? 123456 (BCrypt加密)
-- 注意：如果schema.sql已经插入了admin用户，这里使用INSERT IGNORE避免主键冲突
INSERT IGNORE INTO `user` (`id`, `phone`, `password`, `nickname`, `avatar`, `gender`, `birthday`, `email`, `role`, `status`) VALUES
(1, '13800000001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理�?, NULL, 1, '1990-01-01', 'admin@movie.com', 3, 1),
(9999, '13800000002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'sysadmin2', NULL, 1, '1992-02-02', 'admin2@movie.com', 3, 1),
(2, '13800138000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张三', NULL, 1, '1995-05-15', 'zhangsan@example.com', 1, 1),
(3, '13900139000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李四', NULL, 2, '1998-08-20', 'lisi@example.com', 1, 1),
(4, '13700137000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王五', NULL, 1, '1992-03-10', 'wangwu@example.com', 2, 1),
(5, '13600136000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵六', NULL, 2, '1996-12-25', 'zhaoliu@example.com', 2, 1);

-- ==================== 电影数据 ====================
-- INSERT IGNORE：库中已有相�?id 时跳过该行，避免 1062 主键冲突（可重复执行脚本�?-- poster：与 name 为同一部影片；URL �?TMDB 该片�?poster_path（w500），禁止与其它影片混�?INSERT IGNORE INTO `movie` (`id`, `name`, `poster`, `type`, `director`, `actors`, `duration`, `release_date`, `rating`, `intro`, `trailer_url`, `status`) VALUES
(1, '流浪地球2', 'https://image.tmdb.org/t/p/w500/cAS2e9hUwu6Ydsx7byXj16H00Ai.jpg', '科幻/冒险', '郭帆', '吴京,刘德�?李雪�?, 173, '2023-01-22', 8.3, '太阳即将毁灭，人类在地球表面建造出巨大的推进器，寻找新的家园。然而宇宙之路危机四伏，为了拯救地球，为了人类能在漫长的2500年后抵达新的家园，流浪地球时代的年轻人再次挺身而出，展开争分夺秒的生死之战�?, 'https://video.example.com/trailer1.mp4', 1),
(2, '满江�?, 'https://image.tmdb.org/t/p/w500/eqcH2KZZMJUvpYM1SWhch2XpSyp.jpg', '剧情/悬疑', '张艺�?, '沈腾,易烊千玺,张译', 159, '2023-01-22', 7.8, '南宋绍兴年间，岳飞死后四年，秦桧率兵与金国会谈。会谈前夜，金国使者死在宰相驻地，所携密信也不翼而飞。小兵张大与亲兵营副统领孙均机缘巧合被裹挟进这巨大阴谋之中，一夜之间风云变幻�?, 'https://video.example.com/trailer2.mp4', 1),
(3, '深海', 'https://image.tmdb.org/t/p/w500/yIuyHCFijTkL8oRONSgZHWbFJp9.jpg', '动画/奇幻', '田晓�?, '苏鑫,王亭�?滕奎�?, 112, '2023-01-22', 7.5, '一位少女在神秘海底世界中追寻探索，邂逅一段独特的生命旅程。影片采�?粒子水墨"的创新技术，呈现出瑰丽的视觉奇观�?, 'https://video.example.com/trailer3.mp4', 1),
(4, '无名', 'https://image.tmdb.org/t/p/w500/wrl4GLZQ3gwnjO1bhPPVySgd0Mr.jpg', '剧情/犯罪', '程�?, '梁朝�?王一�?周迅', 134, '2023-01-24', 7.6, '地下工作者们冒着生命危险，为新中国的建立做出了巨大贡献。影片讲述了他们不为人知的故事�?, 'https://video.example.com/trailer4.mp4', 1),
(5, '熊出没·伴我熊芯', 'https://image.tmdb.org/t/p/w500/9LCQpgnvWjR37o4vVcLrh0OJJF2.jpg', '动画/喜剧', '林永长,邵和麒', '张伟,张秉君,谭笑', 116, '2023-01-22', 7.2, '熊大熊二与光头强探寻熊妈妈身世，在机器人与真相之间展开冒险。', 'https://video.example.com/trailer5.mp4', 1),
(6, '阿凡达：水之�?, 'https://image.tmdb.org/t/p/w500/az6FndKaR11uuxnRQucKJ2mmglg.jpg', '科幻/冒险', '詹姆斯·卡梅隆', '萨姆·沃辛�?佐伊·索尔达娜', 192, '2022-12-16', 8.1, '杰克和奈蒂莉组建了家庭，他们的孩子逐渐成长。然而危机未曾消散，一家人拼尽全力彼此守护、奋力求生，最终来到潘多拉星球临海的岛礁族寻求庇护�?, 'https://video.example.com/trailer6.mp4', 1),
(7, '保你平安', 'https://image.tmdb.org/t/p/w500/x7iacGicFSZDuFpk39vV9nTQhEA.jpg', '剧情/喜剧', '大鹏', '大鹏,李雪�?尹正', 118, '2023-03-10', 7.9, '一个普通人为了帮助朋友洗清冤屈，踏上了一段啼笑皆非的旅程�?, 'https://video.example.com/trailer7.mp4', 1),
(8, '铃芽之旅', 'https://image.tmdb.org/t/p/w500/x8IcS3iaqo1hayup5m9NTFJAqYJ.jpg', '动画/奇幻', '新海�?, '原菜乃华,松村北斗', 122, '2023-03-24', 8.0, '少女铃芽遇到了为了寻�?�?而踏上旅途的青年。追随着青年的脚步，铃芽来到了山上一片废墟之地，在这里静静伫立着一扇古老的门�?, 'https://video.example.com/trailer8.mp4', 1),
(9, '速度与激情10', 'https://image.tmdb.org/t/p/w500/7BOzdJavykpnCZ5oTYvmtTTbK9O.jpg', '动作/犯罪', '路易斯·莱特里尔', '范·迪塞尔,杰森·莫玛', 141, '2023-05-17', 7.4, '唐老大和他的家族再次面临前所未有的危机，这次的对手是一个神秘而强大的敌人。', 'https://video.example.com/trailer9.mp4', 2),
(10, '变形金刚：超能勇士崛�?, 'https://image.tmdb.org/t/p/w500/k1zmtALC7V8xcbVgpdxpORKmAK9.jpg', '科幻/动作', '史蒂文·卡普尔', '安东尼·拉莫斯,多米尼克·菲什巴克', 127, '2023-06-09', 7.3, '擎天柱和汽车人们面临新的威胁，他们必须与超能勇士联手对抗强大的敌人�?, 'https://video.example.com/trailer10.mp4', 2);

-- 更多电影示例（INSERT IGNORE 可重复执行）
INSERT IGNORE INTO `movie` (`id`, `name`, `poster`, `type`, `director`, `actors`, `duration`, `release_date`, `rating`, `intro`, `trailer_url`, `status`) VALUES
(11, '消失的她', 'https://image.tmdb.org/t/p/w500/cXUFTBsPif5UqHRc7j569mH7KJ1.jpg', '悬疑/犯罪', '崔睿,刘翔', '朱一�?倪妮,文咏�?, 122, '2023-06-22', 7.5, '何非的妻子李木子在结婚周年旅行中离奇消失，一名陌生女子突然出现声称自己才是他的妻子，真相扑朔迷离�?, 'https://video.example.com/trailer11.mp4', 1),
(12, '孤注一�?, 'https://image.tmdb.org/t/p/w500/gjyqQD5LsNOiVIXuczw9joqjiKQ.jpg', '剧情/犯罪', '申奥', '张艺�?金晨,王传�?, 130, '2023-08-08', 7.2, '程序员与模特被海外高薪招聘诱骗，意外落入境外诈骗工厂的陷阱，两人能否逃出生天�?, 'https://video.example.com/trailer12.mp4', 1),
(13, '封神第一部：朝歌风云', 'https://image.tmdb.org/t/p/w500/n3Vy8oJEGqvaFurE7e7QJbF4mGs.jpg', '奇幻/史诗', '乌尔�?, '费翔,李雪�?黄渤', 148, '2023-07-20', 7.8, '商王殷寿与狐妖妲己勾结，暴虐无道，引发天谴；昆仑仙人姜子牙携封神榜下山，寻找天下共主以救苍生�?, 'https://video.example.com/trailer13.mp4', 1),
(14, '八角笼中', 'https://image.tmdb.org/t/p/w500/xj8JmcJhqShEm5pdBCpOevAjFzE.jpg', '剧情/运动', '王宝�?, '王宝�?陈永�?史彭�?, 117, '2023-07-06', 7.4, '向腾辉倾注心血想把当地无人照料的孩子培养成才，却陷入舆论漩涡，孩子们的未来该何去何从�?, 'https://video.example.com/trailer14.mp4', 1),
(15, '长安三万�?, 'https://image.tmdb.org/t/p/w500/7wxk8Ka5AGUIjCpEPg4vBOwSSul.jpg', '动画/历史', '谢君�?邹靖', '杨天�?凌振�?, 168, '2023-07-08', 8.2, '安史之乱爆发后数年，诗人高适回忆自己与李白的一生往事，展现大唐群星璀璨的诗意与豪情�?, 'https://video.example.com/trailer15.mp4', 1),
(16, '坚如磐石', 'https://image.tmdb.org/t/p/w500/gESv9WPvbmbOwO50vT6yF2OuWwF.jpg', '剧情/犯罪', '张艺�?, '雷佳�?张国�?于和�?, 127, '2023-09-28', 6.9, '金江市副市长之子苏见明不顾父亲劝阻，调查一桩影响巨大的公车事件，牵出盘根错节的利益集团�?, 'https://video.example.com/trailer16.mp4', 1),
(17, '志愿军：雄兵出击', 'https://image.tmdb.org/t/p/w500/pR7DL8qVbebsE4aBdoEbCRv4JjF.jpg', '战争/历史', '陈凯�?, '唐国�?王砚�?刘劲', 141, '2023-09-28', 7.1, '1950年朝鲜内战爆发，中国人民志愿军跨过鸭绿江，在极不对称条件下与强敌展开殊死较量�?, 'https://video.example.com/trailer17.mp4', 1),
(18, '芭比', 'https://image.tmdb.org/t/p/w500/7dK4kaCB0KuHWQwFrw5w5OgYOnW.jpg', '喜剧/奇幻', '格蕾塔·葛韦格', '玛格特·罗�?瑞恩·高斯�?, 114, '2023-07-21', 7.5, '芭比与肯离开完美的芭比乐园，来到真实世界经历一连串啼笑皆非的冒险与自我觉醒�?, 'https://video.example.com/trailer18.mp4', 1),
(19, '奥本海默', 'https://image.tmdb.org/t/p/w500/a6v21Mgz2w6OQL7ezkQxGbGA92W.jpg', '剧情/传记', '克里斯托弗·诺�?, '基里安·墨�?小罗伯特·唐尼', 180, '2023-08-30', 8.6, '美国理论物理学家罗伯特·奥本海默主导曼哈顿计划，研制出人类首枚原子弹，也背负沉重历史抉择�?, 'https://video.example.com/trailer19.mp4', 1),
(20, '灌篮高手', 'https://image.tmdb.org/t/p/w500/fCUeLzZx6Pq1qm6bA494QBBdGBI.jpg', '动画/运动', '井上雄彦', '仲村宗悟,笠间�?, 124, '2023-04-20', 8.7, '宫城良田为主视角，湘北高中篮球队向全国大赛进军，与山王工业展开宿命对决�?, 'https://video.example.com/trailer20.mp4', 1),
(21, '蜘蛛侠：纵横宇宙', 'https://image.tmdb.org/t/p/w500/6lbnRMuWL2Ie8oOfEpJvuruWaCP.jpg', '动画/科幻', '华金·多斯·桑托�?, '沙梅克·摩�?海莉·斯坦菲尔�?, 140, '2023-06-02', 8.5, '迈尔斯穿越多元宇宙与其他蜘蛛侠并肩作战，却面临整个蜘蛛侠联盟的分歧与考验�?, 'https://video.example.com/trailer21.mp4', 1),
(22, '人生大事', 'https://image.tmdb.org/t/p/w500/bAuR2fjqtuI5uxpJiamUhP3KrzS.jpg', '剧情/家庭', '刘江�?, '朱一�?杨恩�?, 112, '2022-06-24', 7.3, '殡葬师莫三妹在刑满释放后遇到孤儿武小文，两人在啼笑皆非的相处中彼此治愈与成长�?, 'https://video.example.com/trailer22.mp4', 1),
(23, '万里归�?, 'https://image.tmdb.org/t/p/w500/AcacHtZ4LzZvL0Wz6CzvJrXkRqT.jpg', '剧情/战争', '饶晓�?, '张译,王俊�?殷桃', 137, '2022-09-30', 7.2, '北非努米亚爆发战乱，外交官宗大伟与新人成朗逆行深入战区，带领同胞穿越战火踏上回家之路�?, 'https://video.example.com/trailer23.mp4', 1),
(24, '流浪地球', 'https://image.tmdb.org/t/p/w500/tXuQCgx69DxVgeTsU0TkruR3i9O.jpg', '科幻/冒险', '郭帆', '吴京,屈楚�?李光�?, 125, '2019-02-05', 7.9, '太阳即将毁灭，人类在地球表面建造巨大推进器，寻找新家园，年轻人为拯救地球挺身而出�?, 'https://video.example.com/trailer24.mp4', 1),
(25, '你好，李焕英', 'https://image.tmdb.org/t/p/w500/31W7qLEMqQKgdCeCtV9EbVi3bwG.jpg', '喜剧/奇幻', '贾玲', '贾玲,张小�?沈腾', 128, '2021-02-12', 7.7, '贾晓玲意外回�?981年，与年轻时的母亲李焕英相遇，试图让母亲更开心，却逐渐读懂母爱�?, 'https://video.example.com/trailer25.mp4', 1),
(26, '热辣滚烫', 'https://image.tmdb.org/t/p/w500/fI5BIp48yERyYhu7O6XlDT4puSZ.jpg', '剧情/喜剧', '贾玲', '贾玲,雷佳�?张小�?, 129, '2024-02-10', 7.6, '乐莹宅家多年，在经历人生低谷后决定学习拳击，在汗水与坚持中寻找自我与生活的意义�?, 'https://video.example.com/trailer26.mp4', 1);

-- 扩充示例影片（TMDB 主海报，便于列表分页演示�?INSERT IGNORE INTO `movie` (`id`, `name`, `poster`, `type`, `director`, `actors`, `duration`, `release_date`, `rating`, `intro`, `trailer_url`, `status`) VALUES
(27, '沙丘2', 'https://image.tmdb.org/t/p/w500/9uaCR4HEZqxUqgORq0uZqTNm43G.jpg', '科幻/冒险', '丹尼斯·维伦纽�?, '提莫西·查拉梅,赞达�?, 166, '2024-03-01', 8.1, '保罗·厄崔迪与弗雷曼人联合，向毁灭家族的阴谋者发起复仇，并面对沙虫与命运的抉择�?, 'https://video.example.com/trailer27.mp4', 1),
(28, '碟中谍：致命清算（上）', 'https://image.tmdb.org/t/p/w500/JLE97xzfC4gVrB0W0lswXAqRqX.jpg', '动作/惊悚', '克里斯托夫·迈考利', '汤姆·克鲁斯,海莉·阿特维尔', 163, '2023-07-12', 7.6, '伊森·亨特与 IMF 小队追踪威胁全人类的钥匙，在全球追逐与背叛中再次挑战极限。', 'https://video.example.com/trailer28.mp4', 1),
(29, '疾速追杀4', 'https://image.tmdb.org/t/p/w500/dKtgSYi2AwlaHYo1Iqie8wlMsc5.jpg', '动作/犯罪', '查德·斯塔赫斯�?, '基努·里维�?甄子�?, 169, '2023-03-24', 7.7, '约翰·威克寻求击败高桌会的新出路，在巴黎等地迎来系列最漫长一战�?, 'https://video.example.com/trailer29.mp4', 1),
(30, '超级马力欧兄弟大电影', 'https://image.tmdb.org/t/p/w500/kvxefG51enXTQQwlyn09qorJb4s.jpg', '动画/冒险', '亚伦·霍瓦�?, '克里斯·帕拉特,安雅·泰勒-乔伊', 92, '2023-04-05', 7.0, '马力欧与路易吉闯入蘑菇王国，与碧姬公主联手对抗酷霸王�?, 'https://video.example.com/trailer30.mp4', 1),
(31, '银河护卫队3', 'https://image.tmdb.org/t/p/w500/jMT8lBFvumcwSszkMJ31ebSop5U.jpg', '科幻/动作', '詹姆斯·古恩', '克里斯·帕拉特,佐伊·索尔达娜', 150, '2023-05-05', 7.9, '星爵与护卫队为拯救火箭浣熊直面至高进化，系列终章温情与冒险并存。', 'https://video.example.com/trailer31.mp4', 1),
(32, '壮志凌云2：独行侠', 'https://image.tmdb.org/t/p/w500/aHniPlfAQykMFhmbUzfn5qtorC7.jpg', '动作/剧情', '约瑟夫·科辛斯�?, '汤姆·克鲁�?詹妮弗·康纳利', 131, '2022-05-27', 8.2, '独行侠培训新一代飞行员执行高危任务，直面过去与天空的极限�?, 'https://video.example.com/trailer32.mp4', 1),
(33, '闪电�?, 'https://image.tmdb.org/t/p/w500/oOpqVIBaQ5tg8ZBdNUg3mKPF56W.jpg', '科幻/动作', '安德斯·穆斯切�?, '埃兹拉·米�?迈克尔·基�?, 144, '2023-06-16', 6.7, '巴里穿越时间试图拯救母亲，却引发多元宇宙危机与经典英雄的再会�?, 'https://video.example.com/trailer33.mp4', 2),
(34, '子弹列车', 'https://image.tmdb.org/t/p/w500/A66W6jnGhJqS9bHMHjn8jFsHOuS.jpg', '动作/喜剧', '大卫·雷奇', '布拉德·皮�?乔伊·�?, 126, '2022-08-05', 7.2, '多名杀手在同一列新干线列车上相遇，任务与身份交织成一场爆笑混战�?, 'https://video.example.com/trailer34.mp4', 1),
(35, '沙丘', 'https://image.tmdb.org/t/p/w500/r8mrXYnMzaPFCMphAX9G7Z8KJwI.jpg', '科幻/冒险', '丹尼斯·维伦纽�?, '提莫西·查拉梅,丽贝卡·弗格森', 155, '2021-10-22', 7.8, '保罗·厄崔迪随家族前往沙丘星球，卷入香料与权力的宇宙级博弈�?, 'https://video.example.com/trailer35.mp4', 1),
(36, '雷神4：爱与雷�?, 'https://image.tmdb.org/t/p/w500/feVQiWp9Shj77cL2etdCmBXgmfk.jpg', '科幻/动作', '塔伊加·维迪提', '克里斯·海姆斯沃斯,娜塔莉·波特曼', 119, '2022-07-08', 6.2, '索尔与女雷神携手对抗屠神者格尔，在幽默与神话中寻找自我�?, 'https://video.example.com/trailer36.mp4', 2),
(37, '复仇者联盟4：终局之战', 'https://image.tmdb.org/t/p/w500/efPM8aU1UxuWQcjzq7sGbzePEF5.jpg', '科幻/动作', '罗素兄弟', '小罗伯特·唐尼,克里斯·埃文斯', 181, '2019-04-24', 8.4, '复仇者集结逆转灭霸的响指浩劫，终局一战决定宇宙命运。', 'https://video.example.com/trailer37.mp4', 1),
(38, '盗梦空间', 'https://image.tmdb.org/t/p/w500/89W962aAnPS3N3BdKgy2BvUhnCh.jpg', '科幻/悬疑', '克里斯托弗·诺�?, '莱昂纳多·迪卡普里�?约瑟夫·高�?莱维�?, 148, '2010-09-01', 8.8, '盗梦团队潜入他人梦境植入意念，层层梦境中真假难辨�?, 'https://video.example.com/trailer38.mp4', 1),
(39, '蝙蝠侠：黑暗骑士', 'https://image.tmdb.org/t/p/w500/xUX0sVHmukGTYLTyqmSF5hpktOU.jpg', '动作/犯罪', '克里斯托弗·诺�?, '克里斯蒂安·贝�?希斯·莱杰', 152, '2008-07-18', 9.0, '蝙蝠侠与小丑在哥谭的道德与秩序之战，超级英雄电影的里程碑�?, 'https://video.example.com/trailer39.mp4', 1),
(40, '星际穿越', 'https://image.tmdb.org/t/p/w500/c35Vwd9rmMQfaEJuUrJRF3LZWJX.jpg', '科幻/剧情', '克里斯托弗·诺�?, '马修·麦康�?安妮·海瑟�?, 169, '2014-11-12', 8.7, '人类穿越虫洞寻找新家园，父女之爱跨越时间与维度�?, 'https://video.example.com/trailer40.mp4', 1),
(41, '阿凡�?, 'https://image.tmdb.org/t/p/w500/bwKhj6tHlm8hiw9QjhpooJjQWgG.jpg', '科幻/冒险', '詹姆斯·卡梅隆', '萨姆·沃辛�?佐伊·索尔达娜', 162, '2010-01-04', 7.9, '杰克在潘多拉星球化身阿凡达，在冲突与爱情中重新选择立场�?, 'https://video.example.com/trailer41.mp4', 1),
(42, '蝙蝠侠：侠影之谜', 'https://image.tmdb.org/t/p/w500/VwksWozHDudb7i1XBQBYeEfxiP.jpg', '动作/剧情', '克里斯托弗·诺�?, '克里斯蒂安·贝�?连姆·尼森', 140, '2005-06-15', 8.2, '布鲁斯·韦恩游历世界后回到哥谭，以蝙蝠侠身份对抗恐惧与罪恶�?, 'https://video.example.com/trailer42.mp4', 1),
(43, '搏击俱乐�?, 'https://image.tmdb.org/t/p/w500/9Y7Jy2qOeaxKV4ds8HuvOY0IjnN.jpg', '剧情/悬疑', '大卫·芬奇', '布拉德·皮�?爱德华·诺�?, 139, '1999-10-15', 8.4, '失眠白领与神秘肥皂商人创立地下搏击组织，身份与反抗走向失控�?, 'https://video.example.com/trailer43.mp4', 2),
(44, '死侍与金刚狼', 'https://image.tmdb.org/t/p/w500/nSpk8U35rPVlMMfZ1uxHnbC14Nd.jpg', '喜剧/动作', '肖恩·利维', '瑞安·雷诺�?休·杰克曼', 128, '2024-07-26', 7.6, '死侍与金刚狼联手闯入漫威宇宙，打破第四面墙的爆笑冒险�?, 'https://video.example.com/trailer44.mp4', 1),
(45, '巴黎深渊', 'https://image.tmdb.org/t/p/w500/hevqXr5yMHQ64N99PSq9SXIiqBD.jpg', '惊悚/动作', '泽维尔·吉恩斯', '贝热尼丝·贝乔,纳西姆·列斯', 104, '2024-06-05', 5.3, '塞纳河中出现巨型鲨鱼，海洋学家与警方必须阻止灾难波及巴黎。', 'https://video.example.com/trailer45.mp4', 2),
(46, '瞬息全宇�?, 'https://image.tmdb.org/t/p/w500/p8ulGTtp2Syv2U5H32FcWoBQb9v.jpg', '喜剧/科幻', '关家�?丹尼尔·施纳特', '杨紫�?关继�?, 139, '2022-03-25', 7.9, '华裔洗衣店老板娘在多元宇宙中穿梭，拯救家庭与自我认同�?, 'https://video.example.com/trailer46.mp4', 1),
(47, '海洋奇缘2', 'https://image.tmdb.org/t/p/w500/vyAk20KmD0GVp95ZcOgDkoXKq30.jpg', '动画/冒险', '小戴夫·德里克', '奥丽伊·卡瓦洛,道恩·强森', 100, '2024-11-27', 6.8, '莫阿娜收到祖先召唤，与毛伊再次扬帆探索新海域�?, 'https://video.example.com/trailer47.mp4', 1),
(48, '罪人', 'https://image.tmdb.org/t/p/w500/I91EahT9ytqtl4KfA2QCzGlvSD.jpg', '恐怖/惊悚', '瑞恩·库格勒', '迈克尔·B·乔丹,海莉·斯坦菲尔德', 138, '2025-04-18', 7.3, '孪生兄弟回到密西西比故乡，面对音乐与血脉中的古老邪恶。', 'https://video.example.com/trailer48.mp4', 2),
(49, '超能敢死队：冰封之城', 'https://image.tmdb.org/t/p/w500/fJrY8YcBgjS4CUCgN6RCMj2IB2F.jpg', '喜剧/奇幻', '吉尔·克兰', '保罗·路德,麦肯娜·格瑞丝', 115, '2024-03-22', 6.3, '纽约出现古老冰封邪灵，敢死队新一代联手化解危机�?, 'https://video.example.com/trailer49.mp4', 2),
(50, '神鬼战士2', 'https://image.tmdb.org/t/p/w500/PulIVB3W999oXG6fzrwkzaX6Ze.jpg', '动作/剧情', '雷德利·斯科特', '保罗·麦斯卡尔,丹泽尔·华盛顿', 148, '2024-11-22', 6.6, '卢修斯在角斗场与帝国权谋中挣扎，延续史诗复仇与荣耀。', 'https://video.example.com/trailer50.mp4', 1),
(51, '寂静之地：入侵日', 'https://image.tmdb.org/t/p/w500/ote8HmQOgmoAfqFaqVKsEdgD2q4.jpg', '惊悚/科幻', '迈克尔·萨诺斯�?, '露皮塔·尼永奥,约瑟夫·奎�?, 99, '2024-06-28', 6.2, '怪兽入侵首日，幸存者在无声世界中求生�?, 'https://video.example.com/trailer51.mp4', 2),
(52, '疯狂的麦克斯：狂暴女�?, 'https://image.tmdb.org/t/p/w500/thjawbunTiXkoqW6DG0Apl1VS4w.jpg', '动作/科幻', '乔治·米勒', '安雅·泰勒-乔伊,克里斯·海姆斯沃斯', 148, '2024-05-24', 7.5, '弗瑞奥萨从绿洲被掳，在废土中成长为战士并寻求归途�?, 'https://video.example.com/trailer52.mp4', 1),
(53, '惊奇队长2', 'https://image.tmdb.org/t/p/w500/foglorizpSLT8y4hvV2PmFSIk8k.jpg', '科幻/动作', '尼娅·达科斯塔', '布丽·拉尔�?伊曼·韦拉�?, 105, '2023-11-10', 5.4, '三位英雄能力纠缠，联手应对跨星球威胁�?, 'https://video.example.com/trailer53.mp4', 2),
(54, '旺卡', 'https://image.tmdb.org/t/p/w500/kHnjIRs2oqKDW8cV4xFo1uQPai3.jpg', '歌舞/奇幻', '保罗·�?, '提莫西·查拉梅,奥利维娅·科尔�?, 116, '2023-12-08', 7.1, '青年旺卡如何成为巧克力大师的奇幻起源故事�?, 'https://video.example.com/trailer54.mp4', 1),
(55, '哥斯拉大战金�?：帝国崛�?, 'https://image.tmdb.org/t/p/w500/aN3JrkooSviHmiwFxjOSmuTZtga.jpg', '科幻/动作', '亚当·温加�?, '丽贝卡·豪�?布莱恩·泰里·亨�?, 115, '2024-03-29', 6.1, '哥斯拉与金刚联手对抗地心帝国与远古威胁�?, 'https://video.example.com/trailer55.mp4', 1),
(56, '哥斯拉-1.0', 'https://image.tmdb.org/t/p/w500/hkxxMIGaiCTmrEArK7J56JTKUlB.jpg', '剧情/科幻', '山崎贵', '神木隆之介,滨边美波', 125, '2023-11-03', 7.7, '战后日本，哥斯拉再度降临，平民与绝望中寻求反抗。', 'https://video.example.com/trailer56.mp4', 1);

-- 2026-06-07 即将上映批次（INSERT IGNORE 可重复执行；海报与片名一致，来源 OMDb Poster）
INSERT IGNORE INTO `movie` (`id`, `name`, `poster`, `type`, `director`, `actors`, `duration`, `release_date`, `rating`, `intro`, `trailer_url`, `status`) VALUES
(57, '超人', 'https://m.media-amazon.com/images/M/MV5BOGMwZGJiM2EtMzEwZC00YTYzLWIxNzYtMmJmZWNlZjgxZTMwXkEyXkFqcGc@._V1_QL75_UY562_CR35,0,380,562_.jpg', '动作/科幻', 'James Gunn', 'David Corenswet, Rachel Brosnahan, Nicholas Hoult', 129, '2026-06-07', 7.0, '克拉克·肯特在氪星血脉与地球成长之间寻找平衡，以超人身份守护他所相信的真理与正义。', 'https://video.example.com/trailer57.mp4', 2),
(58, '美国队长4', 'https://m.media-amazon.com/images/M/MV5BNDRjY2E0ZmEtN2QwNi00NTEwLWI3MWItODNkMGYwYWFjNGE0XkEyXkFqcGc@._V1_SX300.jpg', '动作/科幻', 'Julius Onah', 'Anthony Mackie, Harrison Ford, Danny Ramirez', 118, '2026-06-07', 5.6, '山姆·威尔逊接任美国队长后卷入国际危机，必须查清幕后全球阴谋。', 'https://video.example.com/trailer58.mp4', 2),
(59, '神奇四侠：第一步', 'https://m.media-amazon.com/images/M/MV5BOGM5MzA3MDAtYmEwMi00ZDNiLTg4MDgtMTZjOTc0ZGMyNTIwXkEyXkFqcGc@._V1_QL75_UX380_CR0,0,380,562_.jpg', '动作/科幻', 'Matt Shakman', 'Pedro Pascal, Vanessa Kirby, Ebon Moss-Bachrach', 115, '2026-06-07', 6.8, '神奇四侠在家人羁绊与英雄使命之间，迎战吞噬者伽拉克图斯与银影侠带来的宇宙级威胁。', 'https://video.example.com/trailer59.mp4', 2),
(60, '雷霆特攻队*', 'https://m.media-amazon.com/images/M/MV5BNDIzNGUwZmYtODM0Yy00NjA3LTgxOGUtOTY0ZGM5MjBkM2I3XkEyXkFqcGc@._V1_QL75_UX380_CR0,0,380,562_.jpg', '动作/犯罪', 'Jake Schreier', 'Florence Pugh, Sebastian Stan, Julia Louis-Dreyfus', 127, '2026-06-07', 7.1, '一群反英雄落入死亡陷阱，被迫执行高危任务并直面各自黑暗的过去。', 'https://video.example.com/trailer60.mp4', 2),
(61, '驯龙高手', 'https://m.media-amazon.com/images/M/MV5BODA5Y2M0NjctNWQzMy00ODRhLWE0MzUtYmE1YTAzZjYyYmQyXkEyXkFqcGc@._V1_QL75_UX380_CR0,20,380,562_.jpg', '动作/喜剧', 'Dean DeBlois', 'Mason Thames, Nico Parker, Gerard Butler', 125, '2026-06-07', 7.7, '伯克岛人类与龙族面临远古威胁，小嗝嗝与没牙仔的友谊成为破局关键。', 'https://video.example.com/trailer61.mp4', 2),
(62, '侏罗纪世界：重生', 'https://m.media-amazon.com/images/M/MV5BNjg2NTcwYWQtYzk4NS00MTJhLWEzZjItMzIxNjk3YzlkYzU0XkEyXkFqcGc@._V1_QL75_UY562_CR0,0,380,562_.jpg', '动作/科幻', 'Gareth Edwards', 'Scarlett Johansson, Mahershala Ali, Jonathan Bailey', 133, '2026-06-07', 5.8, '小队深入赤道禁区，从三只史前巨兽身上获取基因样本，却揭开更危险的秘密。', 'https://video.example.com/trailer62.mp4', 2),
(63, 'F1：狂飙飞车', 'https://m.media-amazon.com/images/M/MV5BNGI0MDI4NjEtOWU3ZS00ODQyLWFhYTgtNGYxM2ZkM2Q2YjE3XkEyXkFqcGc@._V1_QL75_UX380_CR0,0,380,562_.jpg', '动作/剧情', 'Joseph Kosinski', 'Brad Pitt, Damson Idris, Javier Bardem', 155, '2026-06-07', 7.6, '退役 F1 车手复出，与年轻车手搭档征战赛道。', 'https://video.example.com/trailer63.mp4', 2),
(64, '地球特派员', 'https://m.media-amazon.com/images/M/MV5BOWE5ZDMyMWEtOTZjMi00YzFhLWE4OTEtNDc3MDMzZjFmMmIzXkEyXkFqcGc@._V1_QL75_UX380_CR0,0,380,562_.jpg', '动画/喜剧', 'Adrian Molina, Madeline Sharafian, Domee Shi', 'Yonas Kibreab, Zoe Saldana, Remy Edgerly', 98, '2026-06-07', 6.6, '太空迷男孩意外卷入星际外交危机，在异星文明中重新认识自我。', 'https://video.example.com/trailer64.mp4', 2),
(65, '功夫梦：融合之道', 'https://m.media-amazon.com/images/M/MV5BM2MwYTlkY2MtNmUzNy00MTljLThjNDAtZGUzNzMxMzcxNzM5XkEyXkFqcGc@._V1_SX300.jpg', '动作/剧情', 'Jonathan Entwistle', 'Jackie Chan, Ben Wang, Joshua Jackson', 94, '2026-06-07', 6.3, '功夫少年移居纽约，在韩先生与丹尼尔帮助下冲击空手道大赛。', 'https://video.example.com/trailer65.mp4', 2),
(66, '芭蕾杀姬', 'https://m.media-amazon.com/images/M/MV5BNzdhZmY2OTQtYWI4OC00ZThkLTlhZjAtNzE2YzRjM2Q5YjJlXkEyXkFqcGc@._V1_QL75_UX380_CR0,0,380,562_.jpg', '动作/惊悚', 'Len Wiseman', 'Ana de Armas, Keanu Reeves, Ian McShane', 124, '2026-06-07', 6.8, '鲁斯卡罗马培养的刺客为父复仇，杀入地下世界。', 'https://video.example.com/trailer66.mp4', 2),
(67, '米奇17', 'https://m.media-amazon.com/images/M/MV5BZGQwYmEzMzktYzBmMy00NmVmLTkyYTUtOTYyZjliZDNhZGVkXkEyXkFqcGc@._V1_QL75_UX380_CR0,0,380,562_.jpg', '冒险/喜剧', 'Bong Joon Ho', 'Robert Pattinson, Steven Yeun, Michael Monroe', 137, '2026-06-07', 6.7, '可消耗雇员米奇17被派往冰封行星殖民任务，在复制与死亡规则中求生。', 'https://video.example.com/trailer67.mp4', 2),
(68, '星际宝贝', 'https://m.media-amazon.com/images/M/MV5BYmFmZjM1ZTEtYzQ5ZS00MTRmLTkzMDktYWMxNTg2NGE3YjY4XkEyXkFqcGc@._V1_QL75_UX380_CR0,0,380,562_.jpg', '动作/喜剧', 'Dean Fleischer Camp', 'Maia Kealoha, Sydney Agudong, Chris Sanders', 108, '2026-06-07', 6.7, '夏威夷女孩与逃亡外星生物史迪奇相遇，修补破碎家庭。', 'https://video.example.com/trailer68.mp4', 2),
(69, '会计刺客2', 'https://m.media-amazon.com/images/M/MV5BYjFiY2I0NTEtNjdjNy00MTljLThkOWYtMzNiYjYyMDcxYjhkXkEyXkFqcGc@._V1_QL75_UX380_CR0,0,380,562_.jpg', '动作/犯罪', 'Gavin O''Connor', 'Ben Affleck, Jon Bernthal, Cynthia Addai-Robinson', 132, '2026-06-07', 6.6, '克里斯蒂安·沃尔夫以非常手段追查财政部高官遇刺悬案。', 'https://video.example.com/trailer69.mp4', 2),
(70, '疯狂动物城2', 'https://m.media-amazon.com/images/M/MV5BYjg1Mjc3MjQtMTZjNy00YWVlLWFhMWEtMWI3ZTgxYjJmNmRlXkEyXkFqcGc@._V1_QL75_UX380_CR0,0,380,562_.jpg', '动画/动作', 'Jared Bush, Byron Howard', 'Ginnifer Goodwin, Jason Bateman, Ke Huy Quan', 108, '2026-06-07', 7.4, '兔朱迪与狐尼克再度联手侦破动物城史上最棘手的案件。', 'https://video.example.com/trailer70.mp4', 2),
(71, '白雪公主', 'https://m.media-amazon.com/images/M/MV5BY2UwOGUxMzEtMzEyZi00NjEwLTkxOTMtYTljOWEzYjYyMWNjXkEyXkFqcGc@._V1_SX300.jpg', '冒险/奇幻', 'Marc Webb', 'Rachel Zegler, Emilia Faucher, Gal Gadot', 109, '2026-06-07', 2.1, '公主联合七个小矮人与反抗军，对抗邪恶继母解放王国。', 'https://video.example.com/trailer71.mp4', 2),
(72, '铁血战士：劣地', 'https://m.media-amazon.com/images/M/MV5BNTdjZGUxMTItNjRkNS00N2VhLWE4MjMtMjVhODMwMGIxNjUwXkEyXkFqcGc@._V1_QL75_UX380_CR0,0,380,562_.jpg', '动作/科幻', 'Dan Trachtenberg', 'Elle Fanning, Dimitrius Schuster-Koloamatangi, Ravi Narayan', 107, '2026-06-07', 7.2, '被放逐的年轻铁血战士寻找最强对手，与意外盟友踏上险途。', 'https://video.example.com/trailer72.mp4', 2),
(73, '招魂：最后仪式', 'https://m.media-amazon.com/images/M/MV5BM2VmMzRkYzgtMzg2ZC00OTFkLTkwMTYtNTMxNjM2YzI1MjgyXkEyXkFqcGc@._V1_QL75_UX380_CR0,0,380,562_.jpg', '恐怖/悬疑', 'Michael Chaves', 'Patrick Wilson, Vera Farmiga, Mia Tomlinson', 135, '2026-06-07', 6.2, '沃伦夫妇最后一次出马，面对必须直面的邪祟与谜团。', 'https://video.example.com/trailer73.mp4', 2),
(74, '创：战神', 'https://m.media-amazon.com/images/M/MV5BYzNlY2RiYWEtMDA0YS00MTZkLWI5YmUtMDNiZDZlN2E4MTVlXkEyXkFqcGc@._V1_QL75_UY562_CR0,0,380,562_.jpg', '动作/科幻', 'Joachim Ronning', 'Jared Leto, Greta Lee, Jeff Bridges', 119, '2026-06-07', 6.2, '数字世界中的高阶程序战神阿瑞斯被送入现实执行危险任务。', 'https://video.example.com/trailer74.mp4', 2),
(75, '粉碎机器', 'https://m.media-amazon.com/images/M/MV5BOWYxZTM1ZGMtMjg5MC00NzcyLTk0ZTEtZWI0ZThkNDJiYjZmXkEyXkFqcGc@._V1_QL75_UX380_CR0,15,380,562_.jpg', '动作/剧情', 'Benny Safdie', 'Dwayne Johnson, Emily Blunt, Ryan Bader', 123, '2026-06-07', 6.3, '综合格斗与 UFC 冠军马克·克尔的传记故事。', 'https://video.example.com/trailer75.mp4', 2),
(76, '爱丁顿', 'https://m.media-amazon.com/images/M/MV5BNmM0Yzc1ZjAtZTg4My00NDI3LWEwMzAtY2ZkNzMxMWMwOTFlXkEyXkFqcGc@._V1_QL75_UX380_CR0,0,380,562_.jpg', '喜剧/剧情', 'Ari Aster', 'Joaquin Phoenix, Deirdre O''Connell, Emma Stone', 148, '2026-06-07', 6.6, '2020 年小镇警长与市长对峙，邻里矛盾在新墨西哥州爱丁顿升级。', 'https://video.example.com/trailer76.mp4', 2),
(77, '物质主义者', 'https://m.media-amazon.com/images/M/MV5BNmQxMTI1YmEtOGY3Yi00NzVlLWEzMjAtYTI1NWZkNDFiMDg1XkEyXkFqcGc@._V1_QL75_UX380_CR0,15,380,562_.jpg', '喜剧/爱情', 'Celine Song', 'Dakota Johnson, Chris Evans, Pedro Pascal', 116, '2026-06-07', 6.2, '纽约金牌红娘在理想对象与不完美的前任之间难以抉择。', 'https://video.example.com/trailer77.mp4', 2),
(78, '腓尼基计划', 'https://m.media-amazon.com/images/M/MV5BNTJmODQzYmItNTZlMy00Mjg0LTk1NjctYjM4ZGI0NTM3ZTVjXkEyXkFqcGc@._V1_QL75_UX380_CR0,15,380,562_.jpg', '动作/喜剧', 'Wes Anderson', 'Benicio Del Toro, Mia Threapleton, Michael Cera', 101, '2026-06-07', 6.6, '富商指定修女女儿为唯一继承人，父女二人遭各路势力觊觎与追杀。', 'https://video.example.com/trailer78.mp4', 2),
(79, '武器', 'https://m.media-amazon.com/images/M/MV5BNTBhNWJjZWItYzY3NS00M2NkLThmOWYtYTlmNzBmN2UxZWFjXkEyXkFqcGc@._V1_QL75_UY562_CR35,0,380,562_.jpg', '恐怖/悬疑', 'Zach Cregger', 'Julia Garner, Josh Brolin, Alden Ehrenreich', 128, '2026-06-07', 7.4, '同一班级孩童在同一时刻集体失踪，小镇陷入恐慌与猜忌。', 'https://video.example.com/trailer79.mp4', 2),
(80, '业余追击者', 'https://m.media-amazon.com/images/M/MV5BYjhkZjM3ZWYtMjUxMS00YzhlLTkxZWYtMzhkMzFhOTQ1NjRkXkEyXkFqcGc@._V1_QL75_UX380_CR0,0,380,562_.jpg', '动作/惊悚', 'James Hawes', 'Rami Malek, Rachel Brosnahan, Jon Bernthal', 122, '2026-06-07', 6.5, 'CIA 解码员在妻子死于恐袭后，独自追查真相并复仇。', 'https://video.example.com/trailer80.mp4', 2);

-- ==================== 影院数据 ====================
-- 以下 5 条经纬度为真实采集：OpenStreetMap（Overpass）节点/建筑中心 WGS84 → GCJ-02，见 scripts/cinema-osm-sources.json 与 scripts/geocode-cinemas-from-osm.mjs
INSERT IGNORE INTO `cinema` (`id`, `name`, `address`, `region`, `district`, `phone`, `longitude`, `latitude`, `facilities`, `manager_id`, `status`) VALUES
(1, '万达影城(CBD店)', '北京市朝阳区建国路93号万达广场4层', '北京', 'CBD', '010-85123456', 116.4705233, 39.9091333, '3D厅,IMAX厅,杜比全景声,免费WiFi,停车场', 4, 1),
(2, '博纳国际影城(朝阳大悦城店)', '北京市朝阳区朝阳北路101号朝阳大悦城9层', '北京', '朝阳大悦城', '010-85234567', 116.5188583, 39.9245493, '4K厅,VIP厅,免费WiFi,餐饮', 4, 1),
(3, 'CGV影城(西单大悦城店)', '北京市西城区西单北大街131号大悦城10层', '北京', '西单', '010-66345678', 116.3729329, 39.9109268, 'IMAX厅,4DX厅,免费WiFi,停车场', 5, 1),
(4, '金逸影城(三里屯店)', '北京市朝阳区工体北路三里屯太古里南区', '北京', '三里屯', '010-64456789', 116.4543763, 39.9349182, 'VIP厅,杜比全景声,免费WiFi,餐饮', 5, 1),
(5, '耀莱成龙国际影城(五棵松店)', '北京市海淀区复兴路69号五棵松卓展购物中心', '北京', '五棵松', '010-88567890', 116.2794542, 39.9134049, 'IMAX厅,巨幕厅,免费WiFi,停车场', 4, 1);

-- ==================== 影厅数据 ====================
INSERT IGNORE INTO `hall` (`id`, `cinema_id`, `name`, `total_rows`, `total_cols`, `total_seats`, `hall_type`, `seat_layout`, `status`) VALUES
(1, 1, '1号厅', 10, 15, 150, '普通厅', NULL, 1),
(2, 1, '2号厅(IMAX)', 12, 18, 216, 'IMAX�?, NULL, 1),
(3, 1, '3号厅', 8, 12, 96, '普通厅', NULL, 1),
(4, 2, '1号厅', 10, 14, 140, '普通厅', NULL, 1),
(5, 2, '2号厅(VIP)', 6, 10, 60, 'VIP�?, NULL, 1),
(6, 3, '1号厅(IMAX)', 14, 20, 280, 'IMAX�?, NULL, 1),
(7, 3, '2号厅(4DX)', 8, 12, 96, '4DX�?, NULL, 1),
(8, 4, '1号厅', 10, 15, 150, '普通厅', NULL, 1),
(9, 4, '2号厅(VIP)', 5, 8, 40, 'VIP�?, NULL, 1),
(10, 5, '1号厅(IMAX)', 15, 22, 330, 'IMAX�?, NULL, 1);

-- ==================== 场次数据 ====================
-- 今天和未来几天的场次
INSERT IGNORE INTO `schedule` (`id`, `movie_id`, `cinema_id`, `hall_id`, `show_time`, `language`, `version`, `price`, `total_seats`, `available_seats`) VALUES
-- 流浪地球2
(1, 1, 1, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '10:30:00' HOUR_SECOND, '国语', '2D', 45.00, 150, 120),
(2, 1, 1, 2, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '14:00:00' HOUR_SECOND, '国语', 'IMAX', 80.00, 216, 180),
(3, 1, 1, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '19:30:00' HOUR_SECOND, '国语', '2D', 50.00, 150, 95),
(4, 1, 2, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '11:00:00' HOUR_SECOND, '国语', '2D', 48.00, 140, 110),
(5, 1, 3, 6, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '15:30:00' HOUR_SECOND, '国语', 'IMAX', 85.00, 280, 200),

-- 满江�?(6, 2, 1, 3, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '13:00:00' HOUR_SECOND, '国语', '2D', 42.00, 96, 80),
(7, 2, 2, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '16:00:00' HOUR_SECOND, '国语', '2D', 45.00, 140, 100),
(8, 2, 4, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '20:00:00' HOUR_SECOND, '国语', '2D', 48.00, 150, 120),

-- 深海
(9, 3, 1, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '12:00:00' HOUR_SECOND, '国语', '3D', 50.00, 150, 130),
(10, 3, 3, 7, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '17:00:00' HOUR_SECOND, '国语', '4DX', 90.00, 96, 70),

-- 阿凡达：水之�?(11, 6, 1, 2, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '10:00:00' HOUR_SECOND, '英语', 'IMAX 3D', 100.00, 216, 150),
(12, 6, 3, 6, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '13:30:00' HOUR_SECOND, '英语', 'IMAX 3D', 105.00, 280, 200),
(13, 6, 5, 10, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '18:00:00' HOUR_SECOND, '英语', 'IMAX 3D', 110.00, 330, 250),

-- 保你平安
(14, 7, 2, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '14:30:00' HOUR_SECOND, '国语', '2D', 40.00, 140, 120),
(15, 7, 4, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '18:30:00' HOUR_SECOND, '国语', '2D', 42.00, 150, 130),

-- 铃芽之旅
(16, 8, 1, 3, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '15:00:00' HOUR_SECOND, '日语', '2D', 45.00, 96, 85),
(17, 8, 2, 5, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL '20:30:00' HOUR_SECOND, '日语', '2D', 60.00, 60, 50),

-- 后天的场�?(18, 1, 1, 1, DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL '10:30:00' HOUR_SECOND, '国语', '2D', 45.00, 150, 150),
(19, 1, 1, 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL '14:00:00' HOUR_SECOND, '国语', 'IMAX', 80.00, 216, 216),
(20, 2, 1, 3, DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL '13:00:00' HOUR_SECOND, '国语', '2D', 42.00, 96, 96),
(21, 6, 3, 6, DATE_ADD(CURDATE(), INTERVAL 2 DAY) + INTERVAL '15:30:00' HOUR_SECOND, '英语', 'IMAX 3D', 105.00, 280, 280);

-- ==================== 订单数据 ====================
INSERT IGNORE INTO `order` (`id`, `order_no`, `user_id`, `schedule_id`, `movie_id`, `cinema_id`, `seats`, `total_amount`, `status`, `ticket_code`, `qr_code`, `pay_time`, `pay_type`) VALUES
(1, 'ORD202603190001', 2, 1, 1, 1, '5�?�?5�?�?, 90.00, 2, 'TK20260319001', 'https://qr.example.com/tk001.png', '2026-03-18 15:30:00', 2),
(2, 'ORD202603190002', 3, 2, 1, 1, '7�?0�?7�?1�?7�?2�?, 240.00, 2, 'TK20260319002', 'https://qr.example.com/tk002.png', '2026-03-18 16:45:00', 1),
(3, 'ORD202603190003', 2, 6, 2, 1, '4�?�?4�?�?, 84.00, 2, 'TK20260319003', 'https://qr.example.com/tk003.png', '2026-03-19 09:20:00', 2),
(4, 'ORD202603190004', 3, 11, 6, 1, '8�?2�?8�?3�?, 200.00, 2, 'TK20260319004', 'https://qr.example.com/tk004.png', '2026-03-19 08:15:00', 1),
(5, 'ORD202603190005', 2, 3, 1, 1, '6�?0�?, 50.00, 1, NULL, NULL, NULL, NULL);

-- ==================== 评论数据 ====================
INSERT IGNORE INTO `comment` (`id`, `movie_id`, `user_id`, `content`, `rating`) VALUES
(1, 1, 2, '特效震撼，剧情紧凑，是一部值得在影院观看的科幻大片�?, 8.5),
(2, 1, 3, '吴京和刘德华的表演很出色，整体制作水平很高，推荐�?, 8.0),
(3, 2, 2, '张艺谋导演的悬疑片很有意思，沈腾的喜剧表演也很到位�?, 7.5),
(4, 6, 3, '视觉效果依然是顶级的，水下世界的呈现非常美，值得IMAX观看�?, 8.5),
(5, 6, 2, '卡梅隆不愧是大师，每一帧都是艺术品，强烈推荐！', 9.0),
(6, 7, 3, '大鹏的电影总是能让人笑中带泪，这部也不例外，很接地气�?, 8.0),
(7, 8, 2, '新海诚的画面依旧唯美，故事也很感人，音乐也很棒�?, 8.5),
(8, 3, 3, '动画制作精良，色彩绚丽，适合全家观看�?, 7.5);

-- ==================== 资讯数据（分类：影评 / 资讯 / 花絮 / 行业动态）====================
INSERT IGNORE INTO `news` (`id`, `title`, `cover`, `category`, `summary`, `content`, `view_count`, `status`, `publish_time`) VALUES
(1, '《流浪地球2》视听与叙事双升级：一部值得二刷的硬科幻', 'https://img.example.com/news1.jpg', '影评', '节奏更紧凑、世界观更完整，在保留人文内核的同时把工业水准推到新高度。', '《流浪地球2》在前作基础上进一步夯实了「移山计划」与数字生命线的戏剧冲突。太空电梯、月球危机等段落不仅视觉震撼，也服务于主题表达：在末日背景下，个体选择与集体命运如何交织。表演方面，吴京、刘德华、李雪健等形成稳定三角，情绪递进自然。若说遗憾，部分文戏信息密度偏高，首次观影需要跟紧台词。总体是一部完成度很高的国产科幻大片，适合喜欢硬核设定与宏大场面的观众。', 15230, 1, '2026-03-15 10:00:00'),
(2, '《满江红》类型混搭实验：悬疑节奏与喜剧台词能否兼得', 'https://img.example.com/news2.jpg', '影评', '张艺谋将古装悬疑与喜剧班底结合，口碑分化背后是对「观影预期」的不同。', '《满江红》以限时探案为壳，层层反转推动剧情，沈腾、易烊千玺等演员在紧绷节奏里加入大量对白包袱。喜欢传统悬疑的观众可能觉得喜剧段落打断沉浸；偏好春节档轻松氛围的观众则更容易接受这种混搭。摄影与配乐延续了张艺谋近年偏好的强风格化表达。是否「好看」取决于你对类型融合的包容度，建议先放下预设再入场。', 8920, 1, '2026-03-16 14:30:00'),
(3, '清明档多部新片定档，类型涵盖现实题材与动画', 'https://img.example.com/news3.jpg', '资讯', '多部影片宣布清明小长假上映，现实题材与家庭向动画并排亮相。', '据发行方消息，今年清明档将有数部新片与观众见面，涵盖现实议题、青春成长与亲子动画等类型。部分影片已开启预售与点映，具体排片以各地影院为准。业内人士预计，小长假观影需求稳中有升，建议观众提前在购票平台关注场次与票价。', 12450, 1, '2026-03-14 09:00:00'),
(4, '金鸡百花电影节公布征片细则，网络电影单元规则更新', 'https://img.example.com/news4.jpg', '资讯', '组委会发布最新征片说明，对部分单元的报名资格与材料清单作出调整。', '本届电影节继续鼓励多元创作，网络电影单元在版权证明、首发平台说明等方面更新了材料要求。独立制片与青年导演可关注「短片」「处女作」等扶持通道的截止日期。完整细则见电影节官网，报名系统将于指定日期开放。', 9870, 1, '2026-03-12 16:00:00'),
(5, '《流浪地球2》片场花絮：太空电梯戏份拍摄幕后', 'https://img.example.com/news5.jpg', '花絮', '剧组透露太空电梯相关镜头大量使用实景搭建与特殊摄影，现场工作强度极高。', '为呈现太空电梯从地表直冲云霄的压迫感，美术与特效团队搭建了体量巨大的布景，并配合威亚、机械臂完成演员调度。导演组在片场多次试拍以确定镜头语言与节奏，部分镜头历时数日才达到理想效果。花絮片段展现了幕后工种协作的细节，也让观众更理解大场面背后的工作量。', 11230, 1, '2026-03-10 11:00:00'),
(6, '动画电影幕后：原画师如何设计一场三分钟的动作戏', 'https://img.example.com/news6.jpg', '花絮', '从分镜到原画、中割、上色，一支三分钟打斗往往要经历上百张关键帧。', '受访原画师介绍，动作戏首先要与分镜导演对齐节奏与机位，再拆解为关键姿势与过渡张。为了「打得清楚又好看」，团队会参考武术指导的动作设计，并在二维或三维流程中反复修正 timing。花絮中展示了线摄与成片对比，可见幕后迭代对成片质感的影响。', 8450, 1, '2026-03-11 14:00:00'),
(7, '一季度全国电影票房同比回升，三四线城市贡献提升', 'https://img.example.com/news7.jpg', '行业动态', '据行业数据简报，一季度票房结构出现新变化，下沉市场占比继续走高。', '多家数据机构发布一季度市场观察：头部档期仍集中释放票房，同时三四线城市新建影院与活动营销拉动了增量观众。片方与渠道更重视差异化发行与长线放映。分析师提醒，市场恢复与内容供给、票价策略密切相关，后续仍需关注进口片定档与国产片口碑走势。', 9870, 1, '2026-03-12 16:00:00'),
(8, 'IMAX中国与多家院线达成新一轮技术合作意向', 'https://img.example.com/news8.jpg', '行业动态', '合作涉及新增激光厅与维护标准升级，重点提升亮度和对比度体验。', 'IMAX中国与部分院线集团签署合作备忘录，将在重点城市推进新一代激光放映系统部署，并统一运维与培训流程。行业观点认为，高端视听格式竞争加剧，观众对「值得进影院」的体验要求更高，技术升级与内容供给需同步推进。', 5640, 1, '2026-03-17 15:30:00'),
(9, '《奥本海默》：在信息洪流里重建「人」的尺度', 'https://img.example.com/news9.jpg', '影评', '诺兰用非线性叙事把听证、回忆与实验现场拧成一股绳，观众需要耐心，但回报是立体的历史感。', '影片在科学伦理、政治压力与个人良知之间反复拉扯。基里安·墨菲的表演克制却有穿透力，配角群像也各自承担叙事支点。黑白与彩色段落的切换不仅是形式，更帮助观众区分「当下陈述」与「记忆现场」。若你偏好强情节爽片，可能会觉得中段偏沉；若愿意跟随人物心理曲线，这是一部值得静心观看的作品。', 11200, 1, '2026-03-18 09:20:00'),
(10, '《芭比》：粉色寓言里的性别议题与商业片节奏', 'https://img.example.com/news10.jpg', '影评', '高饱和视觉与喜剧桥段降低了议题门槛，也让部分观众觉得「说教感」若隐若现。', '影片把玩具世界观与现实世界并置，用反差制造笑点，同时抛出对身份、规训与选择的讨论。玛格特·罗比与瑞恩·高斯林的对手戏节奏明快，歌舞段落服务主题而非单纯炫技。争议往往来自观众对「喜剧外壳」与「社会表达」比例的不同期待——把它当作一场带观点的狂欢，或许更容易获得观影乐趣。', 13480, 1, '2026-03-18 11:00:00'),
(11, '《沙丘2》：视听史诗升级，叙事仍服务于「世界规则」', 'https://img.example.com/news11.jpg', '影评', '维伦纽瓦延续慢热铺陈，沙虫、政治联姻与宗教隐喻层层叠加，适合喜欢沉浸世界观的观众。', '第二部在场面调度与音效设计上更进一步，沙漠段落几乎把影院当成「体验装置」。提莫西·查拉梅饰演的保罗在预言与责任之间摇摆，戏剧张力来自选择而非单纯打斗。对不熟悉原著的观众，建议先回顾第一部势力关系；一旦进入语境，这是一部在大银幕上极具仪式感的科幻作品。', 10220, 1, '2026-03-19 10:15:00'),
(12, '暑期档前瞻：多部科幻与喜剧定档，亲子动画同步布局', 'https://img.example.com/news12.jpg', '资讯', '片方陆续释出先导物料，档期竞争集中在七月中下旬，预售与点映安排将陆续公布。', '据多方片单信息，今年暑期档将呈现「头部大片 + 类型片 + 家庭向动画」的组合。发行方表示将结合口碑走势灵活调整密钥与长线放映策略。观众可通过官方购票渠道关注主创路演与粉丝专场；具体排片以各地影院系统为准。', 8960, 1, '2026-03-19 14:00:00'),
(13, '青年导演短片单元入围名单揭晓，实验影像与纪实题材并存', 'https://img.example.com/news13.jpg', '资讯', '组委会公布入围作品片单，评审将关注叙事完成度与作者表达的独特性。', '本届短片单元收到来自全国多所高校与独立团队的投稿，入围作品涵盖城市纪实、动画实验与科幻设定等多种形态。终审将在电影节期间举行，部分短片将安排映后谈与产业对接专场，便于投资方与创作者交流。', 5430, 1, '2026-03-19 16:40:00'),
(14, '多地影院推出工作日早场与会员日优惠，拉动非黄金档观影', 'https://img.example.com/news14.jpg', '资讯', '票价策略更细分，早场、午餐档与深夜场形成差异化定价矩阵。', '受访院线运营负责人表示，非黄金档优惠配合片方长线放映，有助于提升座位利用率。部分影城同步上线「双人套票」与餐饮联动。消费者需注意优惠规则中的退改签限制，购票前仔细阅读平台说明。', 6780, 1, '2026-04-01 09:30:00'),
(15, '水下戏份拍摄花絮：安全团队如何为演员制定闭气与减压方案', 'https://img.example.com/news15.jpg', '花絮', '特技统筹介绍，长时间水下镜头需要医学评估、分段拍摄与实时监测配合。', '剧组配备专业潜水教练与医疗顾问，演员在训练池完成逐级适应后再进入拍摄水槽。摄影组使用特制防水 housing 与补光方案，剪辑阶段再把多个「安全片段」无缝衔接。花絮镜头里能看到工作人员在水下打手势沟通，体现了大场面背后严密的安全流程。', 9280, 1, '2026-04-02 11:20:00'),
(16, '古装大戏朝会戏花絮：百套朝服与妆发如何四小时轮换到位', 'https://img.example.com/news16.jpg', '花絮', '造型指导透露，群演分批进场，服装库房按场次提前编号，减少候场混乱。', '朝会戏涉及层级分明的冠服与配饰，梳妆组与服装组采用流水线协作：先到者完成底妆与发髻基础，再到冠帽与佩饰。导演组用预演走位确定机位，正式开拍前反复核对队列。花絮中记录了「抢妆」的紧张一分钟，也是古装剧组日常的真实切片。', 7150, 1, '2026-04-02 15:00:00'),
(17, '纪录片高原拍摄花絮：低温下电池续航与设备防抖的实战对策', 'https://img.example.com/news17.jpg', '花絮', '摄制组分享保暖电池包、三脚架配重与车载充电等经验，强调「预案比勇气重要」。', '高原昼夜温差大，镜头起雾与机械结构收缩是常见问题。团队携带备用机身与干燥箱，重要镜头准备双机位。制片组提前踩点住宿与供氧点，确保人员轮换。花絮片段展示了风雪突至时迅速收设备的演练，对独立纪录片团队也有参考价值。', 4890, 1, '2026-04-03 10:00:00'),
(18, '一批中外合拍片完成备案公示，合拍模式向多元类型拓展', 'https://img.example.com/news18.jpg', '行业动态', '公示信息显示，合拍片在科幻、悬疑与文艺片领域均有新项目进入筹备阶段。', '行业观察人士指出，合拍不仅是资金组合，更是发行渠道与主创资源的互补。片方需在剧本阶段厘清审查与合拍比例要求，避免后期补拍成本失控。后续可关注主要电影节市场单元的合拍片单与主创阵容发布。', 7650, 1, '2026-04-04 09:00:00'),
(19, '窗口期话题再升温：流媒体首播与院线首映如何博弈共赢', 'https://img.example.com/news19.jpg', '行业动态', '平台方与院线协会近期多轮沟通，焦点集中在分账、宣传资源与防盗链措施。', '分析师认为，头部影片仍需要大银幕口碑发酵，中小成本片则更适合探索「院线短窗口 + 平台长线」组合。关键在于透明化数据共享与反盗版协同。观众侧或将看到更多「首映礼 + 线上主创直播」的联动玩法。', 8330, 1, '2026-04-05 13:30:00'),
(20, '虚拟制片（VP）在国产剧组渗透率提升，LED墙与实时预演缩短筹备周期', 'https://img.example.com/news20.jpg', '行业动态', '技术与美术团队联合受访，VP 在科幻与古装题材中已能显著降低外景不确定因素。', '虚拟制片通过实时渲染背景与摄影机追踪，让导演在开拍前就能看到接近成片的构图与光影。国内多家影棚升级 LED 容积与色彩管理流程，培训市场也随之兴起。专家提醒，VP 并非万能，前期数字资产搭建成本仍高，适合有明确视觉目标的剧组评估采用。', 9120, 1, '2026-04-06 16:00:00');

-- ==================== 通知数据 ====================
INSERT IGNORE INTO `notice` (`id`, `user_id`, `content`, `type`, `status`) VALUES
(1, 2, '您购买的《流浪地�?》电影票已出票成功，取票码：TK20260319001，请凭取票码到影院自助取票机取票�?, 1, 1),
(2, 3, '您购买的《流浪地�?》电影票已出票成功，取票码：TK20260319002，请凭取票码到影院自助取票机取票�?, 1, 1),
(3, 2, '您购买的《满江红》电影票已出票成功，取票码：TK20260319003，请凭取票码到影院自助取票机取票�?, 1, 1),
(4, 3, '您购买的《阿凡达：水之道》电影票已出票成功，取票码：TK20260319004，请凭取票码到影院自助取票机取票�?, 1, 0),
(5, 2, '系统将于今晚22:00-23:00进行维护升级，期间可能无法正常使用，请您谅解�?, 3, 0);

-- ==================== 退票申请数�?====================
INSERT IGNORE INTO `refund` (`id`, `order_id`, `user_id`, `reason`, `status`, `reject_reason`, `apply_time`, `audit_time`) VALUES
(1, 1, 2, '临时有事无法观影，申请退�?, 1, NULL, '2026-03-18 16:00:00', '2026-03-18 16:30:00');

-- 重置自增ID（可选）
-- ALTER TABLE `user` AUTO_INCREMENT = 6;
-- ALTER TABLE `movie` AUTO_INCREMENT = 81;
-- ALTER TABLE `cinema` AUTO_INCREMENT = 6;
-- ALTER TABLE `hall` AUTO_INCREMENT = 11;
-- ALTER TABLE `schedule` AUTO_INCREMENT = 22;
-- ALTER TABLE `order` AUTO_INCREMENT = 6;
-- ALTER TABLE `comment` AUTO_INCREMENT = 9;
-- ALTER TABLE `news` AUTO_INCREMENT = 21;
-- ALTER TABLE `notice` AUTO_INCREMENT = 6;
-- ALTER TABLE `refund` AUTO_INCREMENT = 2;

-- 查询验证
SELECT '用户数据' as '表名', COUNT(*) as '记录�? FROM `user`
UNION ALL
SELECT '电影数据', COUNT(*) FROM `movie`
UNION ALL
SELECT '影院数据', COUNT(*) FROM `cinema`
UNION ALL
SELECT '影厅数据', COUNT(*) FROM `hall`
UNION ALL
SELECT '场次数据', COUNT(*) FROM `schedule`
UNION ALL
SELECT '订单数据', COUNT(*) FROM `order`
UNION ALL
SELECT '评论数据', COUNT(*) FROM `comment`
UNION ALL
SELECT '资讯数据', COUNT(*) FROM `news`
UNION ALL
SELECT '通知数据', COUNT(*) FROM `notice`
UNION ALL
SELECT '退票数�?, COUNT(*) FROM `refund`;
