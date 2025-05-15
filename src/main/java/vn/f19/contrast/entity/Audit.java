package vn.f19.contrast.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.Date;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Setter
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@FieldNameConstants
public class Audit {

	@JsonIgnore
	@CreatedBy
	private String createdBy;

	@JsonIgnore
	@CreatedDate
	private Date createdDate;

	@JsonIgnore
	@LastModifiedBy
	private String updatedBy;

	@JsonIgnore
	@LastModifiedDate
	private Date updatedDate;

}
