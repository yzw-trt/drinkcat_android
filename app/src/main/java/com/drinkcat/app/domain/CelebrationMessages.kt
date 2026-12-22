package com.drinkcat.app.domain

object CelebrationMessages {
    private val bundles = listOf(
        CelebrationCopy(
            title = "今天也超棒的！",
            headline = "今日喝水目标达成啦！",
            body = "你刚刚完成了一件看起来很小、但对身体很重要的事。\n" +
                "水分到位的时候，整个人都会更清醒、更舒服一点。\n\n" +
                "认真照顾自己的你，值得被好好夸一句——真行！",
        ),
        CelebrationCopy(
            title = "水分满格啦",
            headline = "耶！今天的喝水 KPI 被你拿下了",
            body = "每一口水都在帮身体运转得更顺畅。\n" +
                "这份坚持超有力量，明天也一起轻松喝够吧～",
        ),
        CelebrationCopy(
            title = "喝水喵为你鼓掌",
            headline = "今日饮水目标已达成",
            body = "谢谢你愿意倾听身体发出的「口渴信号」。\n" +
                "好好喝水的人，运气和状态都不会太差。\n\n" +
                "去伸个懒腰、深呼吸一下，奖励自己十秒钟的发呆吧。",
        ),
        CelebrationCopy(
            title = "小小的胜利",
            headline = "喝水任务：今日份 ✓",
            body = "把目标拆成一次次小口，你就已经赢了。\n" +
                "这种温柔又坚定的自律，特别好看。",
        ),
    )

    fun random(): CelebrationCopy = bundles.random()

    fun preview(): CelebrationCopy = bundles.first()
}
