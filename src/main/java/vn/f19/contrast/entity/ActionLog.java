package vn.f19.contrast.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Table(name = "action_log")
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class ActionLog extends Audit {

	@Id
	@Column(nullable = false, updatable = false)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(length = 100)
	private String module;
	private String code;
	@Column(length = 100)
	private String name;
	@Column(length = 1000)
	private String description;

}
