-- Fix name/poster alignment for known mismatches
USE movie_system;

UPDATE `movie` SET
  `name` = '熊出没·伴我熊芯',
  `director` = '林永长,邵和麒',
  `actors` = '张伟,张秉君,谭笑',
  `type` = '动画/喜剧',
  `duration` = 116,
  `release_date` = '2023-01-22',
  `rating` = 7.2,
  `intro` = '熊大熊二与光头强探寻熊妈妈身世，在机器人与真相之间展开冒险。'
WHERE `id` = 5;

UPDATE `movie` SET
  `name` = '巴黎深渊',
  `director` = '泽维尔·吉恩斯',
  `actors` = '贝热尼丝·贝乔,纳西姆·列斯',
  `type` = '惊悚/动作',
  `duration` = 104,
  `release_date` = '2024-06-05',
  `rating` = 5.3,
  `intro` = '塞纳河中出现巨型鲨鱼，海洋学家与警方必须阻止灾难波及巴黎。'
WHERE `id` = 45;

UPDATE `movie` SET
  `name` = '罪人',
  `director` = '瑞恩·库格勒',
  `actors` = '迈克尔·B·乔丹,海莉·斯坦菲尔德',
  `type` = '恐怖/惊悚',
  `duration` = 138,
  `release_date` = '2025-04-18',
  `rating` = 7.3,
  `intro` = '孪生兄弟回到密西西比故乡，面对音乐与血脉中的古老邪恶。'
WHERE `id` = 48;

-- Gladiator II (TMDB 558449)
UPDATE `movie` SET
  `name` = '神鬼战士2',
  `poster` = 'https://image.tmdb.org/t/p/w500/PulIVB3W999oXG6fzrwkzaX6Ze.jpg'
WHERE `id` = 50;

-- Deadpool & Wolverine (TMDB 533535)
UPDATE `movie` SET `poster` = 'https://image.tmdb.org/t/p/w500/nSpk8U35rPVlMMfZ1uxHnbC14Nd.jpg' WHERE `id` = 44;

-- Godzilla x Kong / Godzilla Minus One
UPDATE `movie` SET `poster` = 'https://image.tmdb.org/t/p/w500/aN3JrkooSviHmiwFxjOSmuTZtga.jpg' WHERE `id` = 55;
UPDATE `movie` SET `poster` = 'https://image.tmdb.org/t/p/w500/hkxxMIGaiCTmrEArK7J56JTKUlB.jpg' WHERE `id` = 56;
