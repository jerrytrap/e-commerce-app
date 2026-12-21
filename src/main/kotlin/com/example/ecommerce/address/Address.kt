package com.example.ecommerce.address

import com.example.ecommerce.common.BaseTimeEntity
import com.example.ecommerce.member.Member
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "address")
class Address(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    val member: Member,
    recipientName: String,
    phone: String,
    zipCode: String,
    address1: String,
    address2: String?,
    isDefault: Boolean,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0
        protected set

    @Column(nullable = false)
    var recipientName: String = recipientName
        protected set

    @Column(nullable = false)
    var phone: String = phone
        protected set

    @Column(nullable = false)
    var zipCode: String = zipCode
        protected set

    @Column(nullable = false)
    var address1: String = address1
        protected set

    var address2: String? = address2
        protected set

    @Column(nullable = false)
    var isDefault: Boolean = isDefault
        protected set

    fun update(
        recipientName: String,
        phone: String,
        zipCode: String,
        address1: String,
        address2: String?,
    ) {
        this.recipientName = recipientName
        this.phone = phone
        this.zipCode = zipCode
        this.address1 = address1
        this.address2 = address2
    }

    fun markAsDefault() {
        this.isDefault = true
    }

    fun unmarkAsDefault() {
        this.isDefault = false
    }
}
