package com.google.android.apps.secrets.util;


import com.google.android.apps.secrets.data.model.Tag;
import com.google.android.apps.secrets.test.common.TestDataFactory;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.Assert.assertEquals;

public class TopicUtilTest {

    @Test
    public void testEnsureLanguageTopicIsFirst() {
        Tag languageTopic = TestDataFactory.makeTag("english");
        languageTopic.languageTopic = true;
        Tag topicOne = TestDataFactory.makeTag("a");
        Tag topicTwo = TestDataFactory.makeTag("e");
        Tag topicThree = TestDataFactory.makeTag("j");
        Tag topicFour = TestDataFactory.makeTag("z");

        List<Tag> topics = new ArrayList<>();
        topics.add(topicThree);
        topics.add(topicOne);
        topics.add(languageTopic);
        topics.add(topicFour);
        topics.add(topicTwo);

        List<Tag> sortedTopics = TopicUtil.ensureLanguageTopicIsFirst(topics);

        assertEquals(sortedTopics.get(0), languageTopic);
        assertEquals(sortedTopics.get(1), topicOne);
        assertEquals(sortedTopics.get(2), topicTwo);
        assertEquals(sortedTopics.get(3), topicThree);
        assertEquals(sortedTopics.get(4), topicFour);
    }
}
