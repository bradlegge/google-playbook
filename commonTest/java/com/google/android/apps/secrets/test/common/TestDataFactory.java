package com.google.android.apps.secrets.test.common;

import com.google.android.apps.secrets.data.model.Content;
import com.google.android.apps.secrets.data.model.Country;
import com.google.android.apps.secrets.data.model.Device;
import com.google.android.apps.secrets.data.model.External;
import com.google.android.apps.secrets.data.model.FeelingLuckyContent;
import com.google.android.apps.secrets.data.model.HomePreference;
import com.google.android.apps.secrets.data.model.Language;
import com.google.android.apps.secrets.data.model.Objective;
import com.google.android.apps.secrets.data.model.PushNotifsPreferences;
import com.google.android.apps.secrets.data.model.SelectableTag;
import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.data.model.TextSize;
import com.google.android.apps.secrets.data.model.TopGuide;
import com.google.android.apps.secrets.data.model.User;
import com.google.android.apps.secrets.data.model.UserHomeSettings;
import com.google.android.apps.secrets.data.model.UserSettings;
import com.google.android.apps.secrets.data.model.Video;
import com.google.android.apps.secrets.data.model.article.ActionItem;
import com.google.android.apps.secrets.data.model.article.Actions;
import com.google.android.apps.secrets.data.model.article.Article;
import com.google.android.apps.secrets.data.model.article.ArticleExample;
import com.google.android.apps.secrets.data.model.article.ContentBlock;
import com.google.android.apps.secrets.data.model.article.Document;
import com.google.android.apps.secrets.data.model.article.DocumentData;
import com.google.android.apps.secrets.data.model.article.ImageContentBlock;
import com.google.android.apps.secrets.data.model.article.Span;
import com.google.android.apps.secrets.data.model.article.SpanData;
import com.google.android.apps.secrets.data.model.article.TextContentBlock;
import com.google.android.apps.secrets.data.model.article.WebData;
import com.google.android.apps.secrets.data.model.card.AchievementFeaturedCard;
import com.google.android.apps.secrets.data.model.card.ContentFeaturedCard;
import com.google.android.apps.secrets.data.model.card.ProgressFeaturedCard;
import com.google.android.apps.secrets.data.model.card.RateAppFeaturedCard;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;

/**
 * Factory class that makes instances of data models with random field values.
 * The aim of this class is to help setting up test fixtures.
 */
public class TestDataFactory {

    private static final Random sRandom = new Random();

    public static String randomUuid() {
        return UUID.randomUUID().toString();
    }

    public static Device makeDevice() {
        Device device = new Device();
        device.deviceToken = randomUuid();
        device.owner = randomUuid();
        return device;
    }

    public static User makeUser(String unique) {
        return new User(randomUuid(),
                unique + "@gmail.com",
                "http://google.com/images/" + unique,
                "display_name_" + unique);
    }

    public static UserSettings makeUserSettings() {
        UserSettings userSettings = new UserSettings();
        userSettings.country = "fr";
        userSettings.language = "gl";
        userSettings.defaultTab = 2;
        userSettings.personalized = true;
        userSettings.homePreferences = makeHomePreferences();
        return userSettings;
    }

    public static List<HomePreference> makeHomePreferences() {
        List<HomePreference> homePreferences = new ArrayList<>();
        homePreferences.add(new HomePreference("best_practice_guide", 0, true));
        homePreferences.add(new HomePreference("latest_best_practices", 1, true));
        homePreferences.add(new HomePreference("latest_posts", 2, true));
        homePreferences.add(new HomePreference("latest_videos", 3, true));
        homePreferences.add(new HomePreference("saved_list", 4, true));
        return homePreferences;
    }

    public static Article makeMinimumArticle() {
        Article article = new Article();
        article.id = randomUuid();
        article.name = "android";
        article.hero = "http://www.elandroidelibre.com/wp-content/uploads/2015/08/smile-api.png";
        article.objective = makeObjective(article.name);
        return article;
    }

    public static List<Content> makeContentList(Content.Type[] types) {
        List<Content> content = new ArrayList<>(types.length);
        for (int i = 0; i < types.length; i++) {
            Content.Type type = types[i];
            switch (type) {
                case ARTICLE:
                    content.add(makeArticle(String.valueOf(i)));
                    break;
                case VIDEO:
                    content.add(makeVideo(String.valueOf(i)));
                    break;
                case EXTERNAL:
                    content.add(makeExternal(String.valueOf(i)));
                    break;
            }
        }
        return content;
    }

    public static List<Content> makeRandomContentList(int size) {
        Random random = new Random();
        Content.Type[] types = new Content.Type[size];
        for (int i = 0; i < size; i++) {
            Content.Type[] allValues = Content.Type.values();
            types[i] = allValues[random.nextInt(allValues.length)];
        }
        return makeContentList(types);
    }

    public static FeelingLuckyContent makeFeelingLuckyContent() {
        FeelingLuckyContent content = new FeelingLuckyContent();
        content.type = "article";
        content.id = randomUuid();
        return content;
    }

    public static Article makeArticle(String unique) {
        Article article = new Article();
        article.id = randomUuid();
        article.name = "Article name " + unique;
        article.hero = "http://www.elandroidelibre.com/wp-content/uploads/2015/08/smile-api.png";
        article.objective = makeObjective(unique);
        article.shareUrl = "https://secrets-api.appspot.com/share/" + article.id;
        article.isNew = false;
        article.isUpdated = false;
        article.read = false;
        article.saved = false;
        article.dismissed = false;
        article.completed = false;
        article.savedDate = new Date();
        article.hash = randomUuid();

        article.language = "en";
        article.actions = new Actions(Actions.Type.NUMBER, makeActionItemList(3));
        article.content = makeArticleContent(
                new ContentBlock.Type[]{ ContentBlock.Type.PARAGRAPH });
        article.examples = makeArticleExampleList(3);
        article.rating = 3;
        article.tags = makeTagList(3);
        article.related = new ArrayList<>();
        article.related.add(makeMinimumArticle());
        article.related.add(makeExternal());
        article.related.add(makeVideo());
        return article;
    }

    public static Article makeArticle() {
        return makeArticle("android");
    }

    public static List<ContentBlock> makeArticleContent(ContentBlock.Type[] blockTypes) {
        List<ContentBlock> content = new ArrayList<>();

        for (ContentBlock.Type blockType : blockTypes) {
            if (blockType.equals(ContentBlock.Type.IMAGE)) {
                content.add(makeImageBlock());
            } else {
                content.add(makeTextBlock(blockType));
            }
        }

        return content;
    }

    public static List<Article> makeArticleList(int count) {
        List<Article> articles = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            articles.add(makeArticle(String.valueOf(i)));
        }
        return articles;
    }

    public static External makeExternal(String unique) {
        External external = new External();
        external.id = randomUuid();
        external.name = "External name " + unique;
        external.hero = "http://www.elandroidelibre.com/wp-content/uploads/2015/08/smile-api.png";
        external.objective = makeObjective(unique);
        external.url = "http://google.com";
        external.shareUrl = external.url;
        external.isNew = false;
        external.read = false;
        external.saved = false;
        external.dismissed = false;
        external.completed = false;
        external.savedDate = new Date();
        external.hash = randomUuid();
        external.url = "http://google.com";
        external.source = "Medium";
        external.icon = "https://prismic-io.s3.amazonaws.com/googlesecretstests/1a1e8ac085d2db1ba08b7ee86eb1c63b7501ab90_earn.png";
        return external;
    }

    public static External makeExternal() {
        return makeExternal("android");
    }

    public static List<External> makeExternalList(int count) {
        List<External> externals = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            externals.add(makeExternal(String.valueOf(i)));
        }
        return externals;
    }

    public static Video makeVideo(String unique) {
        Video video =  new Video();
        video.id = randomUuid();
        video.name = "Video name " + unique;
        video.hero = "http://www.elandroidelibre.com/wp-content/uploads/2015/08/smile-api.png";
        video.objective = makeObjective(unique);
        video.url = "https://youtu.be/GajI0uKyAGE";
        video.shareUrl = video.url;
        video.isNew = false;
        video.read = false;
        video.saved = false;
        video.dismissed = false;
        video.completed = false;
        video.savedDate = new Date();
        video.hash = randomUuid();
        video.source = "Android Developers";
        video.icon = "https://prismic-io.s3.amazonaws.com/googlesecretstests/1a1e8ac085d2db1ba08b7ee86eb1c63b7501ab90_earn.png";
        video.duration = "03:47";
        video.youtubeId = "GajI0uKyAGE";
        return video;
    }

    public static Video makeVideo() {
        return makeVideo("android");
    }

    public static List<Video> makeVideoList(int count) {
        List<Video> videos = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            videos.add(makeVideo(String.valueOf(i)));
        }
        return videos;
    }

    public static Objective makeObjective(String unique) {
        Objective objective = new Objective();
        objective.id = randomUuid();
        objective.title = "Objective title " + unique;
        objective.shortTitle = "Objective short title " + unique;
        objective.description = "objective_description_" + unique;
        objective.icon = "https://prismic-io.s3.amazonaws.com/googlesecretstests/1a1e8ac085d2db1ba08b7ee86eb1c63b7501ab90_earn.png";
        objective.progress = 1.0f;
        objective.color = "#7e57c2";
        objective.language = "en";
        return objective;
    }

    public static Language makeLanguage(String unique) {
        Language language = new Language();
        language.code = "code_" + unique;
        return language;
    }

    public static List<Language> makeLanguages(int size) {
        List<Language> languages = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            languages.add(makeLanguage(String.valueOf(i)));
        }
        return languages;
    }

    public static Country makeCountry(String code) {
        Country country = new Country();
        country.code = code;
        return country;
    }

    public static List<Country> makeCountries(int size) {
        String[] countryCodes = Locale.getISOCountries();
        List<Country> countries = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            String countryCode = countryCodes[i % countryCodes.length];
            countries.add(makeCountry(countryCode));
        }
        return countries;
    }

    public static List<TextSize> makeTextSizes() {
        List<TextSize> textSizes = new ArrayList<>();
        textSizes.add(TextSize.SMALL);
        textSizes.add(TextSize.NORMAL);
        textSizes.add(TextSize.LARGE);
        return textSizes;
    }

    public static List<Objective> makeObjectives(int size) {
        List<Objective> objectives = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            objectives.add(makeObjective(String.valueOf(i)));
        }
        return objectives;
    }

    public static List<TopGuide> makeTopGuides(int noOfGuides) {
        List<TopGuide> topGuides = new ArrayList<>();
        for (int i = 0; i < noOfGuides; i++) {
            Objective objective = makeObjective(String.valueOf(i));
            List<Article> articles = makeArticleList(i);
            topGuides.add(new TopGuide(articles));
        }
        return topGuides;
    }

    public static Tag makeTag() {
        return makeTag("android");
    }

    public static Tag makeTag(String unique) {
        Tag tag = new Tag();
        tag.id = randomUuid();
        tag.title = "Tag title " + unique;
        tag.language = "en";
        return tag;
    }

    public static List<Tag> makeTagList(int size) {
        List<Tag> tags = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            tags.add(makeTag(String.valueOf(i)));
        }
        return tags;
    }

    public static SelectableTag makeSelectableTag(String unique) {
        SelectableTag tag = new SelectableTag();
        tag.id = "id_" + unique;
        tag.title = "Tag title" + unique;
        tag.selected = false;
        return tag;
    }

    public static List<SelectableTag> makeSelectableTagList(int count) {
        List<SelectableTag> tags = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            tags.add(makeSelectableTag(String.valueOf(i)));
        }
        return tags;
    }

    public static TextContentBlock makeTextBlock(ContentBlock.Type type) {
        TextContentBlock textBlock = new TextContentBlock();
        textBlock.type = type;
        textBlock.text = randomUuid();
        return textBlock;
    }

    public static ImageContentBlock makeImageBlock() {
        ImageContentBlock imageBlock = new ImageContentBlock();
        imageBlock.type = ImageContentBlock.Type.IMAGE;
        imageBlock.alt = randomUuid();
        imageBlock.copyright = randomUuid();
        imageBlock.url = "http://www.elandroidelibre.com/wp-content/uploads/2015/08/smile-api.png";
        imageBlock.dimensions = makeDimensions(800, 405);
        return imageBlock;
    }

    public static ImageContentBlock.Dimensions makeDimensions(int width, int height) {
        ImageContentBlock.Dimensions dimensions = new ImageContentBlock.Dimensions();
        dimensions.width = width;
        dimensions.height = height;
        return dimensions;
    }

    public static Span makeSpan(String string) {
        Span span = new Span();
        span.type = Span.Type.STRONG;
        span.start = 0;
        span.end = string.length();
        return span;
    }

    public static Span makeSpanWebHyperlink(String string) {
        Span span = makeSpan(string);
        span.data = makeWebData();
        span.type = Span.Type.HYPERLINK;
        return span;
    }

    public static WebData makeWebData() {
        WebData webData = new WebData();
        webData.type = SpanData.Type.WEB;
        webData.url = "http://android.com";
        return webData;
    }

    public static DocumentData makeDocumentData() {
        DocumentData documentData = new DocumentData();
        documentData.type = SpanData.Type.DOCUMENT;
        documentData.document = makeDocument();
        return documentData;
    }

    public static Document makeDocument() {
        Document document = new Document();
        document.id = randomUuid();
        document.type = Document.Type.VIDEO;
        return document;
    }

    public static List<ActionItem> makeActionItemList(int count) {
        List<ActionItem> actionItems = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            actionItems.add(makeActionItem(String.valueOf(i)));
        }
        return actionItems;
    }

    public static ActionItem makeActionItem(String unique) {
        ActionItem actionItem = new ActionItem();
        actionItem.text = "action item " + unique;
        actionItem.spans = new ArrayList<>();
        actionItem.spans.add(makeSpan("action"));
        return actionItem;
    }

    public static List<ArticleExample> makeArticleExampleList(int count) {
        List<ArticleExample> articleExamples = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            articleExamples.add(makeArticleExample(String.valueOf(i)));
        }
        return articleExamples;
    }

    public static ArticleExample makeArticleExample(String unique) {
        ArticleExample articleExample = new ArticleExample();
        articleExample.title = "article example title " + unique;
        articleExample.subtitle = "article example subtitle " + unique;
        articleExample.icon = "https://prismic-io.s3.amazonaws.com/googlesecretstests/1a1e8ac085d2db1ba08b7ee86eb1c63b7501ab90_earn.png";
        articleExample.url = "http://android.com";
        return articleExample;
    }

    public static RateAppFeaturedCard makeRateAppFeaturedCard() {
        RateAppFeaturedCard featuredCard = new RateAppFeaturedCard();
        featuredCard.id = randomUuid();
        featuredCard.dismissible = true;
        return featuredCard;
    }

    public static AchievementFeaturedCard makeAchievementFeaturedCard() {
        AchievementFeaturedCard featuredCard = new AchievementFeaturedCard();
        featuredCard.id = randomUuid();
        featuredCard.dismissible = true;
        featuredCard.objective = TestDataFactory.makeObjective("objective");
        return featuredCard;
    }

    public static ProgressFeaturedCard makeProgressFeaturedCard() {
        ProgressFeaturedCard featuredCard = new ProgressFeaturedCard();
        featuredCard.id = randomUuid();
        featuredCard.dismissible = true;
        return featuredCard;
    }

    public static ContentFeaturedCard makeContentFeaturedCard(Content content) {
        ContentFeaturedCard featuredCard = new ContentFeaturedCard();
        featuredCard.id = randomUuid();
        featuredCard.dismissible = true;
        featuredCard.content = content;
        return featuredCard;
    }

    public static UserHomeSettings makeEmptyHomeUserSettings() {
        return new UserHomeSettings();
    }

    public static UserHomeSettings makeHomeUserSettings(int numberOfBestPractices,
                                                        int numberOfPosts, int numberOfVideos) {
        List<Content> bestPracticeContent = new ArrayList<>(numberOfBestPractices);
        bestPracticeContent.addAll(makeArticleList(numberOfBestPractices));

        List<Content> postsContent = new ArrayList<>(numberOfPosts);
        postsContent.addAll(makeExternalList(numberOfPosts));

        List<Content> videosContent = new ArrayList<>(numberOfVideos);
        videosContent.addAll(makeVideoList(numberOfVideos));

        UserHomeSettings userHomeSettings = new UserHomeSettings();
        userHomeSettings.latestBestPractices = bestPracticeContent;
        userHomeSettings.latestPosts = postsContent;
        userHomeSettings.latestVideos = videosContent;

        return userHomeSettings;
    }

    public static PushNotifsPreferences makePushNotifsPreferences() {
        PushNotifsPreferences preferences = new PushNotifsPreferences(true, true, true, true, true);
        return preferences;
    }

}