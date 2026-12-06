package ua.lumieretech.server.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ua.lumieretech.server.domain.DeviceToken
import ua.lumieretech.server.dto.RegisterDeviceRequest
import ua.lumieretech.server.repo.DeviceTokenRepository

@Service
class DeviceService(private val devices: DeviceTokenRepository) {

    @Transactional
    fun register(userId: Long, req: RegisterDeviceRequest) {
        val existing = devices.findByToken(req.token)
        if (existing != null) {
            existing.userId = userId
            existing.platform = req.platform
        } else {
            devices.save(DeviceToken(userId = userId, token = req.token, platform = req.platform))
        }
    }

    @Transactional
    fun unregister(userId: Long, token: String) {
        devices.deleteByTokenAndUserId(token, userId)
    }
}