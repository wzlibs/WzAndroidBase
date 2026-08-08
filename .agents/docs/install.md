# Cài đặt bộ skill theo từng dự án

Phiên bản hiện tại chỉ hỗ trợ cài đặt theo từng dự án. Mỗi dự án sử dụng workflow cần có
một bộ `.agents/` tự chứa đầy đủ skill, template, tài liệu workflow và các artifact sinh
ra trong quá trình triển khai. Chỉ cần copy hoặc symlink bộ này vào project là có thể dùng
ngay.

Package này vẫn giữ `.agents/skills/` làm đường dẫn trung lập mặc định và ưu tiên
OpenCode, vì OpenCode có thể tự phát hiện skill ở vị trí này.

## Cấu trúc chuẩn

Copy hoặc symlink toàn bộ package vào repo đích dưới `.agents/`, đồng thời giữ nguyên cấu
trúc bên trong package. Mỗi project phải có cấu trúc tự chứa như sau:

```
project/
├── .agents/
│   ├── skills/
│   │   ├── analyst/SKILL.md
│   │   ├── architect/SKILL.md
│   │   ├── developer/SKILL.md
│   │   └── reviewer/SKILL.md
│   ├── dispatcher/
│   │   ├── __main__.py
│   │   ├── cli.py
│   │   └── core.py
│   ├── workflow-dispatcher.py
│   ├── templates/
│   │   ├── sdd-template.md
│   │   ├── plan-template.md
│   │   └── task-template.md
│   ├── docs/
│   │   └── workflow.md
│   └── workflow/
│       ├── current-feature          # con trỏ 1 dòng, feature-slug đang hoạt động
│       └── <feature-slug>/
│           ├── plan.md
│           └── tasks/
│               └── 01-<slug>.md
└── docs/
    └── sdd/
        └── <feature-slug>.md
```

`examples/` và chính `install.md` này chỉ là tài liệu tham khảo cho người thiết lập
package; không cần copy chúng vào repo sử dụng package.

SDD nằm ở `docs/sdd/` (không nằm dưới `.agents/`) vì đây là tài liệu sản phẩm dài hạn,
không thuộc về hạ tầng agent. Nó nên nằm cùng chỗ với các tài liệu sản phẩm/nghiệp vụ khác
của dự án.

Plan và Task nằm dưới `.agents/workflow/` vì đây là implementation/workflow artifacts của
quy trình agent. Sau khi hoàn thành, chúng không còn tham gia điều phối workflow, nhưng có
thể được giữ lại như lịch sử triển khai của feature.

`.agents/workflow/current-feature` là file text 1 dòng, chứa feature-slug đang được thao
tác gần nhất. Nhờ file này, mỗi skill tự biết cần xử lý SDD/plan/task nào khi được gọi mà
không được truyền tham số — người dùng không phải tự tay truyền lại đường dẫn giữa các
bước. Xem mục "Handoff tự động giữa các role" trong `docs/workflow.md`.

## OpenCode

### Cài tự động

Từ source package, chạy installer với đường dẫn project đích:

```text
python install.py "C:\path\to\your-project"
```

Installer tự copy toàn bộ thành phần runtime cần thiết vào `.agents/` và tạo
`docs/sdd/`. Dùng `--dry-run` để xem trước, hoặc `--force` khi cập nhật package đã cài:

```text
python install.py "C:\path\to\your-project" --dry-run
python install.py "C:\path\to\your-project" --force
```

Installer không đụng vào `.agents/workflow/` của project đích.

OpenCode tự động tìm skill tại `.agents/skills/<name>/SKILL.md` dưới project root. Công
cụ này cũng kiểm tra `.opencode/skills/` và `.claude/skills/`, nhưng `.agents/skills/` là
đường dẫn trung lập mà package này dùng làm mặc định. Không cần cấu hình thêm: khi các
file đã ở đúng chỗ, OpenCode sẽ liệt kê `analyst`, `architect`, `developer`, và `reviewer`
như các skill có thể dùng.

Dispatcher không phải là một skill; đây là CLI điều phối nằm trong package. Nó dùng
`opencode run` làm adapter mặc định và gọi từng skill theo status trong task files. Chạy từ
project root sau khi cài package:

```text
python .agents/workflow-dispatcher.py --project-root . --auto run "Mô tả feature"
```

Để dùng một executable OpenCode khác, truyền `--opencode <path>`. Adapter được tách khỏi
workflow engine để có thể bổ sung CLI khác trong tương lai.

## Claude Code

Nếu Claude Code tương thích với symlink tại `.claude/skills/<name>/SKILL.md`, mỗi dự án có
thể trỏ `.claude/skills` về bộ skill project-local trong `.agents/skills/`:

```sh
ln -s ../.agents/skills .claude/skills
```

Các phần còn lại (template, `docs/workflow.md`, cũng như các file plan/task/SDD được tạo
ra) vẫn nằm trong chính project đó và được đọc bằng đường dẫn tương đối từ project root.

## CLI khác (vd. Codex)

Chưa cần giải quyết trong phiên bản này. Có thể bổ sung adapter hoặc integration cho các
CLI khác ở giai đoạn sau, dựa trên cùng cấu trúc project-local trong `.agents/`.
