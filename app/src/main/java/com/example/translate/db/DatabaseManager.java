package com.example.translate.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
// 👇 必须加这个导入！
import com.example.translate.Account;
import com.example.translate.ExternalAccountUtil;
import com.example.translate.model.CultureBean;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static DatabaseManager instance;
    private final Context mContext;


    // 新增：仅首次启动时插入初始数据（避免重复插入）
    public void initDefaultDataIfNeeded(String dbName) {
        DBHelper helper = new DBHelper(mContext, dbName);
        SQLiteDatabase db = helper.getReadableDatabase();
        if (db == null) return;
        // 先检查表中是否有数据，无数据时才插入初始值
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + DBHelper.TABLE_NAME, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        if (count == 0) {
            // 根据数据库名称判断使用哪种语言的预设数据
            String[] initDataList;
            // ✅ 正确提取基础库名：one / two / three / four（不影响账号）
            // 例如：two_zhangsan.db → two
            String baseName = dbName.replaceAll("_.*", "").replace(".db", "");

            switch (baseName) {
                case "two": // 英语数据库
                    initDataList = getEnglishData();
                    break;
                case "three": // 俄语数据库
                    initDataList = getRussianData();
                    break;
                case "four": // 法语数据库
                    initDataList = getFrenchData();
                    break;
                case "one": // 汉语数据库
                default:
                    initDataList = getChineseData();
                    break;
            }

            // 批量插入对应语言数据
            for (String data : initDataList) {
                String insertSql = "INSERT INTO " + DBHelper.TABLE_NAME + " VALUES " + data;
                db.execSQL(insertSql);
            }
        }
        db.close();
        helper.close();
    }
    //四个数据库对应初始值
    // 汉语数据库内容（原样）
    private String[] getChineseData() {
        return new String[]{
                "('关键词', '中国文化含义', '英国文化含义', '美国文化含义', '俄罗斯文化含义', '法国文化含义')",
                "('龙','吉祥、权威、帝王、神圣','邪恶、怪兽、恐怖、毁灭','邪恶、怪兽、恐怖、毁灭','力量、智慧、水神、守护','力量、守护、神秘、智慧')",
                "('凤凰','重生、吉祥、皇后、高贵','重生、纯洁、神话、希望','重生、希望、高贵、美好','火、重生、不朽、神圣','重生、不朽、高贵、神圣')",
                "('麒麟','祥瑞、仁德、太平、吉祥','神秘、稀有、传说','祥瑞、高贵、神话','祥瑞、智慧、守护','高贵、神秘、吉祥')",
                "('乌龟','长寿、稳重、吉祥、守护','缓慢、固执、保守','长寿、坚韧、稳重','长寿、智慧、永恒','稳重、长寿、坚韧')",
                "('喜鹊','吉祥、喜事、好运、团圆','唠叨、烦人、吵闹','吉祥、希望、喜悦','吉祥、好运、喜庆','喜悦、吉祥、希望')",
                "('蝙蝠','福气、好运、吉祥、财富','恐惧、吸血鬼、不祥','恐惧、不祥、黑暗','神秘、黑暗、不祥','神秘、不祥、黑暗')",
                "('狗','忠诚、陪伴、吉祥、守护','忠诚、伴侣、神圣、友善','忠诚、家人、伙伴、友善','忠诚、守护、神圣、智慧','忠诚、伴侣、友善、守护')",
                "('猫','神秘、温顺、吉祥、陪伴','神秘、女巫、不祥','可爱、伴侣、家人','神秘、独立、温柔','优雅、神秘、独立')",
                "('狮子','权威、勇敢、吉祥、守护','勇敢、王室、力量','勇敢、力量、守护','勇敢、力量、王者','王室、力量、勇敢')",
                "('狼','团结、野性、凶猛、不祥','野性、贪婪、危险','野性、自由、独立','自由、野性、勇敢','自由、野性、神秘')",
                "('鹰','勇猛、高远、权威、吉祥','勇猛、自由、力量','自由、勇猛、胜利','勇猛、自由、神圣','勇猛、自由、胜利')",
                "('猫头鹰','智慧、神秘、不祥、死亡','智慧、神秘、魔法、预言','智慧、神秘、夜晚、孤独','智慧、神秘、魔法、不祥','智慧、神秘、夜晚、孤独')",
                "('红色','喜庆、吉祥、好运、幸福','危险、暴力、禁忌、战争','爱情、热情、勇气、危险','喜庆、生命、温暖、好运','爱情、热情、革命、勇敢')",
                "('黄色','尊贵、皇权、财富、吉祥','懦弱、胆怯、禁忌','阳光、希望、快乐','神圣、皇权、财富','皇家、尊贵、光明')",
                "('白色','纯洁、丧葬、肃穆、哀悼','纯洁、神圣、和平、婚礼','纯洁、和平、神圣、婚礼','纯洁、和平、神圣、光明','纯洁、神圣、婚礼、和平')",
                "('黑色','庄重、肃穆、丧葬、神秘','优雅、神秘、死亡','神秘、悲伤、权威','神秘、庄重、永恒','神秘、庄重、优雅')",
                "('蓝色','宁静、深远、希望、理智','冷静、理智、高贵','自由、冷静、希望','宁静、深远、神圣','冷静、自由、高贵')",
                "('绿色','生机、自然、和平、希望','生机、青春、自然','自然、生机、健康','生机、春天、希望','自然、生机、青春')",
                "('菊花','长寿、吉祥、哀悼、怀念','真理、智慧、深情、悲伤','真理、希望、深情、怀念','纯洁、忠诚、神圣、美好','纯洁、忠诚、神圣、美好')",
                "('梅花','坚韧、傲骨、高洁、吉祥','坚韧、希望、寒冬','坚韧、不屈、希望','坚韧、傲骨、高洁','坚韧、傲骨、高洁')",
                "('兰花','高洁、典雅、君子、淡泊','优雅、高贵、神秘','优雅、纯洁、美好','高洁、典雅、高贵','优雅、高洁、典雅')",
                "('竹子','气节、坚韧、君子、虚心','坚韧、生长、希望','坚韧、成长、活力','坚韧、虚心、高洁','坚韧、优雅、虚心')",
                "('牡丹','富贵、吉祥、华丽、繁荣','华丽、高贵、美好','华丽、富贵、繁荣','富贵、华丽、吉祥','华丽、高贵、繁荣')",
                "('玫瑰','爱情、浪漫、美丽、吉祥','爱情、浪漫、婚礼','爱情、浪漫、美丽','爱情、浪漫、美丽','爱情、浪漫、美丽')",
                "('月亮','团圆、思念、温柔、女性','神秘、浪漫、夜晚、魔法','浪漫、神秘、温柔、孤独','温柔、浪漫、神秘、守护','浪漫、温柔、神秘、夜晚')",
                "('太阳','光明、希望、权威、生命','光明、希望、生命','光明、自由、生命','光明、生命、神圣','光明、生命、希望')",
                "('河流','生命、智慧、流动、时间','生命、时间、流动、变化','生命、自由、流动、希望','生命、力量、母亲、守护','生命、时间、流动、变化')",
                "('松树','长寿、坚韧、不屈、君子','坚韧、永恒、希望、守护','坚韧、永恒、不屈、希望','坚韧、永恒、不屈、神圣','坚韧、永恒、不屈、希望')",
                "('柳树','温柔、离别、柔韧、生机','离别、悲伤、柔韧','柔韧、生机、希望','温柔、柔韧、生机','柔韧、温柔、生机')",
                "('莲花','纯洁、高雅、圣洁、吉祥','纯洁、神圣、美好','纯洁、高雅、神圣','纯洁、圣洁、高雅','纯洁、神圣、高雅')"
        };
    }
    // 英语数据库内容（外文+中文注释）
    private String[] getEnglishData() {
        return new String[]{
                "('关键词', '中国文化含义', '英国文化含义', '美国文化含义', '俄罗斯文化含义', '法国文化含义')",
                "('Dragon','auspicious, authority (吉祥权威)','evil monster (邪恶怪兽)','evil monster (邪恶怪兽)','power, wisdom (力量智慧)','power, mystery (力量神秘)')",
                "('Phoenix','rebirth, luck (重生吉祥)','rebirth, purity (重生纯洁)','rebirth, hope (重生希望)','fire, immortality (火与不朽)','rebirth, nobility (重生高贵)')",
                "('Qilin','blessing, virtue (祥瑞仁德)','mysterious legend (神秘传说)','auspicious nobility (祥瑞高贵)','wisdom, guardian (智慧守护)','noble mystery (高贵神秘)')",
                "('Tortoise','longevity, steady (长寿稳重)','slow, conservative (缓慢保守)','longevity, tough (长寿坚韧)','longevity, wisdom (长寿智慧)','steady, tough (稳重坚韧)')",
                "('Magpie','joy, good luck (喜事吉祥)','noisy, annoying (吵闹烦人)','joy, hope (喜悦希望)','festive, lucky (喜庆好运)','joy, hope (喜悦希望)')",
                "('Bat','blessing, wealth (福气财富)','fear, vampire (恐惧吸血鬼)','fear, darkness (恐惧黑暗)','mystery, darkness (神秘黑暗)','mystery, darkness (神秘黑暗)')",
                "('Dog','loyal, companion (忠诚陪伴)','loyal, friendly (忠诚友善)','loyal, family (忠诚家人)','loyal, guardian (忠诚守护)','loyal, companion (忠诚伴侣)')",
                "('Cat','mysterious, gentle (神秘温顺)','mysterious, witch (神秘女巫)','cute, family (可爱家人)','independent, gentle (独立温柔)','elegant, independent (优雅独立)')",
                "('Lion','brave, guardian (勇敢守护)','brave, royal (勇敢王室)','brave, power (勇敢力量)','brave, kingly (勇敢王者)','royal, brave (王室勇敢)')",
                "('Wolf','wild, united (野性团结)','wild, dangerous (野性危险)','wild, free (野性自由)','free, brave (自由勇敢)','free, mysterious (自由神秘)')",
                "('Eagle','brave, lofty (勇猛高远)','brave, free (勇猛自由)','free, brave (自由勇猛)','brave, sacred (勇猛神圣)','brave, victorious (勇猛胜利)')",
                "('Owl','wisdom, mystery (智慧神秘)','wisdom, magic (智慧魔法)','wisdom, lonely (智慧孤独)','wisdom, ominous (智慧不祥)','wisdom, night (智慧夜晚)')",
                "('Red','festive, lucky (喜庆吉祥)','danger, violence (危险暴力)','love, passion (爱情热情)','vitality, warm (生命温暖)','passion, courage (热情勇敢)')",
                "('Yellow','noble, wealthy (尊贵财富)','cowardly, taboo (懦弱禁忌)','sunny, happy (阳光快乐)','sacred, noble (神圣尊贵)','royal, bright (皇家光明)')",
                "('White','pure, funeral (纯洁丧葬)','pure, peaceful (纯洁和平)','pure, holy (纯洁神圣)','pure, bright (纯洁光明)','pure, wedding (纯洁婚礼)')",
                "('Black','solemn, mysterious (庄重神秘)','elegant, death (优雅死亡)','mysterious, authoritative (神秘权威)','solemn, eternal (庄重永恒)','elegant, solemn (优雅庄重)')",
                "('Blue','peaceful, rational (宁静理智)','calm, noble (冷静高贵)','free, hopeful (自由希望)','deep, sacred (深远神圣)','calm, elegant (冷静优雅)')",
                "('Green','vitality, nature (生机自然)','vitality, youth (生机青春)','natural, healthy (自然健康)','spring, hopeful (春天希望)','natural, youthful (自然青春)')",
                "('Chrysanthemum','longevity, mourn (长寿哀悼)','truth, sorrow (真理悲伤)','truth, miss (真理怀念)','pure, loyal (纯洁忠诚)','pure, sacred (纯洁神圣)')",
                "('Plum blossom','tough, proud (坚韧傲骨)','tough, winter (坚韧寒冬)','tough, unyielding (坚韧不屈)','tough, noble (坚韧高洁)','tough, elegant (坚韧优雅)')",
                "('Orchid','noble, elegant (高洁典雅)','elegant, mysterious (优雅神秘)','elegant, pure (优雅纯洁)','noble, elegant (高洁典雅)','elegant, pure (优雅纯洁)')",
                "('Bamboo','integrity, modest (气节虚心)','tough, growing (坚韧生长)','tough, energetic (坚韧活力)','modest, noble (虚心高洁)','tough, elegant (坚韧优雅)')",
                "('Peony','wealth, prosperous (富贵繁荣)','gorgeous, noble (华丽高贵)','gorgeous, wealthy (华丽富贵)','wealthy, lucky (富贵吉祥)','gorgeous, noble (华丽高贵)')",
                "('Rose','love, romantic (爱情浪漫)','love, wedding (爱情婚礼)','love, beautiful (爱情美丽)','love, beautiful (爱情美丽)','love, romantic (爱情浪漫)')",
                "('Moon','reunion, miss (团圆思念)','mysterious, romantic (神秘浪漫)','romantic, lonely (浪漫孤独)','gentle, guardian (温柔守护)','romantic, night (浪漫夜晚)')",
                "('Sun','bright, hopeful (光明希望)','bright, vital (光明生命)','bright, free (光明自由)','bright, sacred (光明神圣)','bright, vital (光明生命)')",
                "('River','life, wisdom (生命智慧)','life, change (生命变化)','life, free (生命自由)','life, mother (生命母亲)','life, time (生命时间)')",
                "('Pine','longevity, firm (长寿坚韧)','tough, eternal (坚韧永恒)','unyielding, hopeful (不屈希望)','unyielding, sacred (不屈神圣)','unyielding, eternal (不屈永恒)')",
                "('Willow','gentle, parting (温柔离别)','parting, sad (离别悲伤)','flexible, vital (柔韧生机)','gentle, vital (温柔生机)','flexible, gentle (柔韧温柔)')",
                "('Lotus','pure, elegant (纯洁高雅)','pure, holy (纯洁神圣)','pure, sacred (纯洁神圣)','pure, noble (纯洁高雅)','pure, holy (纯洁神圣)')"
        };
    }
    // 法语数据库内容（法文+中文注释）
    private String[] getFrenchData() {
        return new String[]{
                "('关键词', '中国文化含义', '英国文化含义', '美国文化含义', '俄罗斯文化含义', '法国文化含义')",
                "('dragon','chance, autorité (吉祥权威)','monstre maléfique (邪恶怪兽)','monstre maléfique (邪恶怪兽)','pouvoir, sagesse (力量智慧)','pouvoir, mystère (力量神秘)')",
                "('phénix','renaissance, chance (重生吉祥)','renaissance, pureté (重生纯洁)','renaissance, espoir (重生希望)','feu, immortalité (火与不朽)','renaissance, noblesse (重生高贵)')",
                "('qilin','bonheur, vertu (祥瑞仁德)','légende mystérieuse (神秘传说)','noblesse chance (祥瑞高贵)','sagesse, gardien (智慧守护)','noblesse mystère (高贵神秘)')",
                "('tortue','longévité, stabilité (长寿稳重)','lent, conservateur (缓慢保守)','longévité, ténacité (长寿坚韧)','longévité, sagesse (长寿智慧)','stabilité, ténacité (稳重坚韧)')",
                "('pie','joie, chance (喜事吉祥)','bruyant, agaçant (吵闹烦人)','joie, espoir (喜悦希望)','fête, chance (喜庆好运)','joie, espoir (喜悦希望)')",
                "('Chauve-souris','bonheur, richesse (福气财富)','peur, vampire (恐惧吸血鬼)','peur, noirceur (恐惧黑暗)','mystère, noirceur (神秘黑暗)','mystère, noirceur (神秘黑暗)')",
                "('chien','loyal, compagnon (忠诚陪伴)','loyal, amical (忠诚友善)','loyal, famille (忠诚家人)','loyal, gardien (忠诚守护)','loyal, compagnon (忠诚伴侣)')",
                "('chat','mystérieux, doux (神秘温顺)','mystérieux, sorcière (神秘女巫)','mignon, famille (可爱家人)','indépendant, doux (独立温柔)','élégant, indépendant (优雅独立)')",
                "('lion','brave, gardien (勇敢守护)','brave, royal (勇敢王室)','brave, pouvoir (勇敢力量)','brave, roi (勇敢王者)','royal, brave (王室勇敢)')",
                "('loup','sauvage, uni (野性团结)','sauvage, dangereux (野性危险)','sauvage, libre (野性自由)','libre, brave (自由勇敢)','libre, mystère (自由神秘)')",
                "('aigle','brave, haut (勇猛高远)','brave, libre (勇猛自由)','libre, victorieux (自由胜利)','brave, sacré (勇猛神圣)','brave, victorieux (勇猛胜利)')",
                "('chouette','sagesse, mystère (智慧神秘)','sagesse, magie (智慧魔法)','sagesse, solitaire (智慧孤独)','sagesse, sinistre (智慧不祥)','sagesse, nuit (智慧夜晚)')",
                "('rouge','fête, chance (喜庆吉祥)','danger, violence (危险暴力)','amour, passion (爱情热情)','vie, chaleur (生命温暖)','passion, courage (热情勇敢)')",
                "('jaune','noble, richesse (尊贵财富)','lâche, tabou (懦弱禁忌)','ensoleillé, joyeux (阳光快乐)','sacré, noble (神圣尊贵)','royal, lumineux (皇家光明)')",
                "('blanc','pur, deuil (纯洁丧葬)','pur, paix (纯洁和平)','pur, sacré (纯洁神圣)','pur, lumineux (纯洁光明)','pur, mariage (纯洁婚礼)')",
                "('noir','solennel, mystère (庄重神秘)','élégant, mort (优雅死亡)','mystère, autorité (神秘权威)','solennel, éternel (庄重永恒)','élégant, solennel (优雅庄重)')",
                "('bleu','calme, rationnel (宁静理智)','calme, noble (冷静高贵)','libre, espoir (自由希望)','profond, sacré (深远神圣)','calme, élégant (冷静优雅)')",
                "('vert','vitalité, nature (生机自然)','vitalité, jeunesse (生机青春)','naturel, sain (自然健康)','printemps, espoir (春天希望)','naturel, jeune (自然青春)')",
                "('chrysanthème','longévité, deuil (长寿哀悼)','vérité, chagrin (真理悲伤)','vérité, manque (真理怀念)','pur, loyal (纯洁忠诚)','pur, sacré (纯洁神圣)')",
                "('fleur de prunier','ténacité, fierté (坚韧傲骨)','ténacité, hiver (坚韧寒冬)','ténacité, inflexible (坚韧不屈)','ténacité, noble (坚韧高洁)','ténacité, élégant (坚韧优雅)')",
                "('orchidée','noble, élégant (高洁典雅)','élégant, mystère (优雅神秘)','élégant, pur (优雅纯洁)','noble, élégant (高洁典雅)','élégant, pur (优雅纯洁)')",
                "('bambou','intégrité, modestie (气节虚心)','ténacité, croissance (坚韧生长)','ténacité, énergie (坚韧活力)','modeste, noble (虚心高洁)','ténacité, élégant (坚韧优雅)')",
                "('pivoine','richesse, prospérité (富贵繁荣)','magnifique, noble (华丽高贵)','magnifique, riche (华丽富贵)','riche, chance (富贵吉祥)','magnifique, noble (华丽高贵)')",
                "('rose','amour, romantique (爱情浪漫)','amour, mariage (爱情婚礼)','amour, beau (爱情美丽)','amour, beau (爱情美丽)','amour, romantique (爱情浪漫)')",
                "('lune','réunion, manque (团圆思念)','mystère, romantique (神秘浪漫)','romantique, solitaire (浪漫孤独)','doux, gardien (温柔守护)','romantique, nuit (浪漫夜晚)')",
                "('soleil','lumineux, espoir (光明希望)','lumineux, vie (光明生命)','lumineux, libre (光明自由)','lumineux, sacré (光明神圣)','lumineux, vie (光明生命)')",
                "('rivière','vie, sagesse (生命智慧)','vie, changement (生命变化)','vie, libre (生命自由)','vie, mère (生命母亲)','vie, temps (生命时间)')",
                "('pin','longévité, ferme (长寿坚韧)','ténacité, éternel (坚韧永恒)','inflexible, espoir (不屈希望)','inflexible, sacré (不屈神圣)','inflexible, éternel (不屈永恒)')",
                "('saule','doux, départ (温柔离别)','départ, triste (离别悲伤)','flexible, vital (柔韧生机)','doux, vital (温柔生机)','flexible, doux (柔韧温柔)')",
                "('lotus','pur, élégant (纯洁高雅)','pur, sacré (纯洁神圣)','pur, sacré (纯洁神圣)','pur, noble (纯洁高雅)','pur, sacré (纯洁神圣)')"
        };
    }
    // 俄语数据库内容（俄文+中文注释）
    private String[] getRussianData() {
        return new String[]{
                "('关键词', '中国文化含义', '英国文化含义', '美国文化含义', '俄罗斯文化含义', '法国文化含义')",
                "('Дракон','удача, власть (吉祥权威)','злой монстр (邪恶怪兽)','злой монстр (邪恶怪兽)','сила, мудрость (力量智慧)','сила, тайна (力量神秘)')",
                "('Феникс','возрождение, удача (重生吉祥)','возрождение, чистота (重生纯洁)','возрождение, надежда (重生希望)','огонь, бессмертие (火与不朽)','возрождение, благородство (重生高贵)')",
                "('Цилинь','благословение, добродетель (祥瑞仁德)','таинственная легенда (神秘传说)','благородство удача (祥瑞高贵)','мудрость, охранник (智慧守护)','благородство тайна (高贵神秘)')",
                "('Черепаха','долголетие, стабильность (长寿稳重)','медленный, консервативный (缓慢保守)','долголетие, стойкость (长寿坚韧)','долголетие, мудрость (长寿智慧)','стабильность, стойкость (稳重坚韧)')",
                "('Сорока','радость, удача (喜事吉祥)','шумный, раздражающий (吵闹烦人)','радость, надежда (喜悦希望)','праздник, удача (喜庆好运)','радость, надежда (喜悦希望)')",
                "('Летучая мышь','благословение, богатство (福气财富)','страх, вампир (恐惧吸血鬼)','страх, тьма (恐惧黑暗)','тайна, тьма (神秘黑暗)','тайна, тьма (神秘黑暗)')",
                "('Собака','верный, компаньон (忠诚陪伴)','верный, дружелюбный (忠诚友善)','верный, семья (忠诚家人)','верный, охранник (忠诚守护)','верный, компаньон (忠诚伴侣)')",
                "('Кошка','таинственная, нежная (神秘温顺)','таинственная, ведьма (神秘女巫)','милая, семья (可爱家人)','независимая, нежная (独立温柔)','элегантная, независимая (优雅独立)')",
                "('Лев','храбрый, охранник (勇敢守护)','храбрый, королевский (勇敢王室)','храбрый, сила (勇敢力量)','храбрый, король (勇敢王者)','королевский, храбрый (王室勇敢)')",
                "('Волк','дикий, единый (野性团结)','дикий, опасный (野性危险)','дикий, свободный (野性自由)','свободный, храбрый (自由勇敢)','свободный, таинственный (自由神秘)')",
                "('Орел','храбрый, высокий (勇猛高远)','храбрый, свободный (勇猛自由)','свободный, победный (自由胜利)','храбрый, священный (勇猛神圣)','храбрый, победный (勇猛胜利)')",
                "('Сова','мудрость, тайна (智慧神秘)','мудрость, магия (智慧魔法)','мудрость, одинокий (智慧孤独)','мудрость, зловещий (智慧不祥)','мудрость, ночь (智慧夜晚)')",
                "('Красный','праздник, удача (喜庆吉祥)','опасность, насилие (危险暴力)','любовь, страсть (爱情热情)','жизнь, тепло (生命温暖)','страсть, смелость (热情勇敢)')",
                "('Желтый','благородный, богатство (尊贵财富)','трусливый, запретный (懦弱禁忌)','солнечный, веселый (阳光快乐)','священный, благородный (神圣尊贵)','королевский, светлый (皇家光明)')",
                "('Белый','чистый, траур (纯洁丧葬)','чистый, мир (纯洁和平)','чистый, священный (纯洁神圣)','чистый, светлый (纯洁光明)','чистый, свадьба (纯洁婚礼)')",
                "('Черный','торжественный, тайна (庄重神秘)','элегантный, смерть (优雅死亡)','тайна, власть (神秘权威)','торжественный, вечный (庄重永恒)','элегантный, торжественный (优雅庄重)')",
                "('Синий','спокойный, разумный (宁静理智)','спокойный, благородный (冷静高贵)','свободный, надежда (自由希望)','глубокий, священный (深远神圣)','спокойный, элегантный (冷静优雅)')",
                "('Зеленый','жизнь, природа (生机自然)','жизнь, молодость (生机青春)','природный, здоровый (自然健康)','весна, надежда (春天希望)','природный, молодой (自然青春)')",
                "('Хризантема','долголетие, траур (长寿哀悼)','истина, горе (真理悲伤)','истина, скука (真理怀念)','чистый, верный (纯洁忠诚)','чистый, священный (纯洁神圣)')",
                "('Слива','стойкость, гордость (坚韧傲骨)','стойкость, зима (坚韧寒冬)','стойкость, непреклонный (坚韧不屈)','стойкость, благородный (坚韧高洁)','стойкость, элегантный (坚韧优雅)')",
                "('Орхидея','благородный, элегантный (高洁典雅)','элегантный, тайна (优雅神秘)','элегантный, чистый (优雅纯洁)','благородный, элегантный (高洁典雅)','элегантный, чистый (优雅纯洁)')",
                "('Бамбук','целостность, скромность (气节虚心)','стойкость, рост (坚韧生长)','стойкость, энергия (坚韧活力)','скромный, благородный (虚心高洁)','стойкость, элегантный (坚韧优雅)')",
                "('Пион','богатство, процветание (富贵繁荣)','великолепный, благородный (华丽高贵)','великолепный, богатый (华丽富贵)','богатый, удача (富贵吉祥)','великолепный, благородный (华丽高贵)')",
                "('Роза','любовь, романтика (爱情浪漫)','любовь, свадьба (爱情婚礼)','любовь, красивый (爱情美丽)','любовь, красивый (爱情美丽)','любовь, романтика (爱情浪漫)')",
                "('Луна','встреча, тоска (团圆思念)','тайна, романтика (神秘浪漫)','романтика, одинокий (浪漫孤独)','нежный, охранник (温柔守护)','романтика, ночь (浪漫夜晚)')",
                "('Солнце','светлый, надежда (光明希望)','светлый, жизнь (光明生命)','светлый, свободный (光明自由)','светлый, священный (光明神圣)','светлый, жизнь (光明生命)')",
                "('Река','жизнь, мудрость (生命智慧)','жизнь, перемена (生命变化)','жизнь, свобода (生命自由)','жизнь, мать (生命母亲)','жизнь, время (生命时间)')",
                "('Сосна','долголетие, твердый (长寿坚韧)','стойкость, вечный (坚韧永恒)','непреклонный, надежда (不屈希望)','непреклонный, священный (不屈神圣)','непреклонный, вечный (不屈永恒)')",
                "('Ива','нежный, разлука (温柔离别)','разлука, грустный (离别悲伤)','гибкий, жизнеспособный (柔韧生机)','нежный, жизнеспособный (温柔生机)','гибкий, нежный (柔韧温柔)')",
                "('Лотос','чистый, элегантный (纯洁高雅)','чистый, священный (纯洁神圣)','чистый, священный (纯洁神圣)','чистый, благородный (纯洁高雅)','чистый, священный (纯洁神圣)')"
        };
    }
    //四个数据库初始值 end

    private DatabaseManager(Context context)
    {
        this.mContext = context.getApplicationContext();
    }

    // 单例模式
    public static synchronized DatabaseManager getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseManager(context);
        }
        return instance;
    }

    // 根据语言获取对应数据库名
    public String getDbNameByLanguage(String language) {
        // 1. 先根据语言拿到【基础库名】
        String baseDbName = "one";
        switch (language) {
            case "汉语":
                baseDbName = "one";
                break;
            case "英语":
                baseDbName = "two";
                break;
            case "法语":
                baseDbName = "four";
                break;
            case "俄语":
                baseDbName = "three";
                break;
            default:
                baseDbName = "one";
        }
        // 2. 再拼账号后缀（这一步必须放 switch 后面！）
        Account account = ExternalAccountUtil.getAccount(mContext);
        if (account != null) {
            return baseDbName + "_" + account.getUsername() + ".db";
        } else {
            return baseDbName + ".db";
        }
    }

    // 安全获取字符串（避免列不存在/值为空报错）
    private String getStringSafely(Cursor cursor, String columnName) {
        // 第一步：先校验cursor是否为空
        if (cursor == null) {
            return "";
        }
        // 第二步：根据列名获取列索引（核心修复：定义columnIndex变量）
        int columnIndex = cursor.getColumnIndex(columnName);
        // 第三步：校验索引是否有效（列不存在）或值是否为空
        if (columnIndex == -1 || cursor.isNull(columnIndex)) {
            return ""; // 空值兜底
        }
        // 第四步：返回列的字符串值
        return cursor.getString(columnIndex);
    }

    // 额外补充：按索引取值的重载方法（适配你之前的索引调用场景）
    private String getStringSafely(Cursor cursor, int columnIndex) {
        if (cursor == null || columnIndex == -1 || cursor.isNull(columnIndex)) {
            return "";
        }
        return cursor.getString(columnIndex);
    }

    // 查询指定数据库所有数据
    public List<CultureBean> queryAllData(String dbName) {
        List<CultureBean> list = new ArrayList<>();
        // 1. 打开对应数据库
        DBHelper helper = new DBHelper(mContext, dbName);
        SQLiteDatabase db = helper.getReadableDatabase();
        if (db == null) return list;
        // 确保表存在（双重保障，即使DBHelper建表失败也能兜底）
        createCultureTableIfNotExists(db);
        // 查询所有6列数据
        Cursor cursor = db.query(
                DBHelper.TABLE_NAME, // 使用常量，避免拼写错误
                new String[]{DBHelper.COL_KEY, DBHelper.COL_CHINA, DBHelper.COL_ENGLAND,
                        DBHelper.COL_AMERICA, DBHelper.COL_RUSSIA, DBHelper.COL_FRANCE},
                null, null, null, null, null
        );
        // 3. 遍历游标，给6列赋值
        if (cursor.moveToFirst()) {
            do {
                CultureBean bean = new CultureBean();
                // 严格按照建表列顺序取值：key → china → england → america → russia → france
                bean.setKey(getStringSafely(cursor, 0));         // 第1列：key
                bean.setChina(getStringSafely(cursor, 1));       // 第2列：china
                bean.setEngland(getStringSafely(cursor, 2));     // 第3列：england
                bean.setAmerica(getStringSafely(cursor, 3));     // 第4列：america
                bean.setRussia(getStringSafely(cursor, 4));      // 第5列：russia
                bean.setFrance(getStringSafely(cursor, 5));      // 第6列：france
                list.add(bean);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        helper.close();
        return list;
    }

    // 新增数据
    public void insertData(String dbName, CultureBean bean) {
        DBHelper helper = new DBHelper(mContext, dbName);
        SQLiteDatabase db = helper.getWritableDatabase();
        if (db == null) return;
        // 确保表存在
        createCultureTableIfNotExists(db);
        ContentValues values = new ContentValues();
        values.put("关键词", bean.getKey());
        values.put("china", bean.getChina());
        values.put("england", bean.getEngland()); // 新增
        values.put("america", bean.getAmerica()); // 新增
        values.put("russia", bean.getRussia());   // 新增
        values.put("france", bean.getFrance());   // 新增
        // 插入数据（INSERT OR REPLACE 替代先删后插，更高效）
        db.insertWithOnConflict(DBHelper.TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        // 关闭所有资源
        db.close();
        helper.close();
    }

    // 删除数据
    public void deleteData(String dbName, String key) {
        DBHelper helper = new DBHelper(mContext, dbName);
        SQLiteDatabase db = helper.getWritableDatabase();
        createCultureTableIfNotExists(db); // 确保表存在
        db.delete(DBHelper.TABLE_NAME, DBHelper.COL_KEY + "=?", new String[]{key});
        db.close();
        helper.close();
    }

    // 根据关键词查询数据（诊断功能）
    public CultureBean queryByKey(String dbName, String key) {
        DBHelper helper = new DBHelper(mContext, dbName);
        SQLiteDatabase db = helper.getReadableDatabase();
        if (db == null) return null;
        createCultureTableIfNotExists(db);
        Cursor cursor = db.query(DBHelper.TABLE_NAME, null,
                DBHelper.COL_KEY + "=?", new String[]{key},
                null, null, null);
        CultureBean bean = null;
        if (cursor.moveToFirst()) {
            bean = new CultureBean();
            bean.setKey(getStringSafely(cursor, DBHelper.COL_KEY));
            bean.setChina(getStringSafely(cursor, DBHelper.COL_CHINA));
            bean.setEngland(getStringSafely(cursor, DBHelper.COL_ENGLAND));
            bean.setAmerica(getStringSafely(cursor, DBHelper.COL_AMERICA));
            bean.setRussia(getStringSafely(cursor, DBHelper.COL_RUSSIA));
            bean.setFrance(getStringSafely(cursor, DBHelper.COL_FRANCE));
        }
        cursor.close();
        db.close();
        helper.close();
        return bean;
    }

    // 兜底：确保culture表存在（关键修复表不存在问题）
    private void createCultureTableIfNotExists(SQLiteDatabase db) {
        // 核心：添加 IF NOT EXISTS，表已存在时不执行建表，避免报错
        String createTableSql = "CREATE TABLE IF NOT EXISTS " + DBHelper.TABLE_NAME + " (" +
                DBHelper.COL_KEY + " TEXT PRIMARY KEY," +
                DBHelper.COL_CHINA + " TEXT," +
                DBHelper.COL_ENGLAND + " TEXT," +
                DBHelper.COL_AMERICA + " TEXT," +
                DBHelper.COL_RUSSIA + " TEXT," +
                DBHelper.COL_FRANCE + " TEXT)";
        try {
            db.execSQL(createTableSql); // 捕获异常，避免崩溃
        } catch (Exception e) {
            Log.e("DatabaseManager", "建表失败：" + e.getMessage());
        }
    }

}
