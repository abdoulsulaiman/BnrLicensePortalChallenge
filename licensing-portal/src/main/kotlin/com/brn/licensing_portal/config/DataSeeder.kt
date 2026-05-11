package com.brn.licensing_portal.config

import com.brn.licensing_portal.helpers.enums.RoleType
import com.brn.licensing_portal.identity.model.Institution
import com.brn.licensing_portal.identity.model.Role
import com.brn.licensing_portal.identity.model.User
import com.brn.licensing_portal.identity.repository.InstitutionRepository
import com.brn.licensing_portal.identity.repository.UserRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component

@Component
class DataSeeder(
    private val userRepository: UserRepository,
    private val institutionRepository: InstitutionRepository,
    private val passwordEncoder: PasswordEncoder
) : CommandLineRunner {

    override fun run(vararg args: String?) {

        if (userRepository.count() > 0) {
            println("Seed already exists, skipping...")
            return
        }

        println("Seeding database...")

        val role=Role(
            id = "ROLE-001",
            name = "ADMIN",
            description = "System Admin"
        )

        val role1=Role(
            id = "ROLE-001",
            name = "APPLICANT",
            description = "System Admin"
        )
        val role2=Role(
            id = "ROLE-001",
            name = "REVIEWER",
            description = "System Admin"
        )

        val role3=Role(
            id = "ROLE-001",
            name = "REVIEWER",
            description = "System Admin"
        )

        val institution = Institution(
            id = "INST-001",
            name = "Bank of Kigali",
            institutionType = "COMMERCIAL_BANK",
            registrationNumber = "REG-001",
            email = "info@bk.rw",
            phoneNumber = "0788000000",
            address = "Kigali, Rwanda"
        )

        institutionRepository.save(institution)

        val users = listOf(
            User(
                id = "USER-001",
                email = "admin@nbr.rw",
                password = passwordEncoder.encode("Password@123"),
                firstName = "System",
                lastName = "Admin",
                role = role,
                institution = null
            ),
            User(
                id = "USER-002",
                email = "applicant@bk.rw",
                password = passwordEncoder.encode("Password@123"),
                firstName = "John",
                lastName = "Applicant",
                role = role1,
                institution = institution
            ),
            User(
                id = "USER-003",
                email = "reviewer@nbr.rw",
                password = passwordEncoder.encode("Password@123"),
                firstName = "Grace",
                lastName = "Reviewer",
                role = role2,
                institution = null
            ),
            User(
                id = "USER-004",
                email = "approver@nbr.rw",
                password = passwordEncoder.encode("Password@123"),
                firstName = "Sarah",
                lastName = "Approver",
                role = role3,
                institution = null
            )
        )

        userRepository.saveAll(users)

        println("Database seeding completed successfully")
    }
}