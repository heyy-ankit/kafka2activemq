package com.example.kafka2activemq;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.example.kafka2activemq.route.KafkaManualCommitProcessor;
import org.apache.camel.Exchange;
import org.apache.camel.Message;
import org.apache.camel.component.kafka.KafkaConstants;
import org.apache.camel.component.kafka.consumer.KafkaManualCommit;
import org.junit.jupiter.api.Test;

class KafkaManualCommitProcessorTest {

    private final KafkaManualCommitProcessor processor = new KafkaManualCommitProcessor();

    @Test
    void shouldCommitWhenHeaderPresent() throws Exception {
        Exchange exchange = mock(Exchange.class);
        Message message = mock(Message.class);
        KafkaManualCommit manualCommit = mock(KafkaManualCommit.class);

        org.mockito.Mockito.when(exchange.getIn()).thenReturn(message);
        org.mockito.Mockito.when(message.getHeader(KafkaConstants.MANUAL_COMMIT, KafkaManualCommit.class)).thenReturn(manualCommit);

        processor.process(exchange);

        verify(manualCommit).commit();
    }

    @Test
    void shouldSkipWhenHeaderAbsent() throws Exception {
        Exchange exchange = mock(Exchange.class);
        Message message = mock(Message.class);

        org.mockito.Mockito.when(exchange.getIn()).thenReturn(message);
        org.mockito.Mockito.when(message.getHeader(KafkaConstants.MANUAL_COMMIT, KafkaManualCommit.class)).thenReturn(null);

        processor.process(exchange);

        verify(message).getHeader(KafkaConstants.MANUAL_COMMIT, KafkaManualCommit.class);
        verifyNoMoreInteractions(message);
    }
}
