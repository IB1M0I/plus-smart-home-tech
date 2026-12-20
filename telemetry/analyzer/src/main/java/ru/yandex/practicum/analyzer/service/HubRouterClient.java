package ru.yandex.practicum.analyzer.service;

import com.google.protobuf.Timestamp;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.analyzer.persistence.model.Action;
import ru.yandex.practicum.grpc.telemetry.event.ActionTypeProto;
import ru.yandex.practicum.grpc.telemetry.event.DeviceActionProto;
import ru.yandex.practicum.grpc.telemetry.event.DeviceActionRequest;
import ru.yandex.practicum.grpc.telemetry.hubrouter.HubRouterControllerGrpc.HubRouterControllerBlockingStub;

import java.time.Instant;

/**
 * gRPC-клиент для отправки команд устройствам в сервис Hub Router.
 * <p>
 * Использует blocking-стаб {@link HubRouterControllerBlockingStub},
 * настроенный через свойства {@code grpc.client.hub-router.*}.
 */
@Slf4j
@Service
public class HubRouterClient {
    private final HubRouterControllerBlockingStub hubRouter;

    /**
     * Создаёт клиент с внедрённым gRPC-стабом Hub Router.
     *
     * @param hubRouter blocking-стаб сервиса Hub Router
     */
    public HubRouterClient(@GrpcClient("hub-router") HubRouterControllerBlockingStub hubRouter) {
        this.hubRouter = hubRouter;
    }

    /**
     * Отправляет запрос на выполнение действия устройства
     * в рамках сценария. Ошибки отправки логируются
     * и не прерывают обработку снапшота.
     *
     * @param hubId        идентификатор хаба
     * @param scenarioName название сценария
     * @param sensorId     идентификатор устройства
     * @param action       действие для выполнения
     */
    public void send(String hubId, String scenarioName, String sensorId, Action action) {
        DeviceActionProto.Builder actionProto = DeviceActionProto.newBuilder()
                .setSensorId(sensorId)
                .setType(ActionTypeProto.valueOf(action.getType().name()));
        if (action.getValue() != null) {
            actionProto.setValue(action.getValue());
        }

        Instant now = Instant.now();
        DeviceActionRequest request = DeviceActionRequest.newBuilder()
                .setHubId(hubId)
                .setScenarioName(scenarioName)
                .setAction(actionProto)
                .setTimestamp(Timestamp.newBuilder()
                        .setSeconds(now.getEpochSecond())
                        .setNanos(now.getNano()))
                .build();

        try {
            hubRouter.handleDeviceAction(request);
        } catch (Exception e) {
            log.error("Не удалось отправить действие {} для сценария {}", sensorId, scenarioName, e);
        }
    }
}
