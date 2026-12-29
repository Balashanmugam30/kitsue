# Frozen comparison

The [preparer](../../tools/vision/prepare.py) groups shared sources, bursts, near duplicates and crop neighbours before partitioning. The [RGB replay](../../tools/vision/rgb_data.py) uses those IDs and verifies labels against the original archive. 139 groups across 3,550 training, 707 validation and 640 development-test crops. No group crosses a partition. Unknown label sets differ across partitions. Physical identity leakage cannot be excluded without source metadata. The private split ledger contains anonymised group and crop identifiers, label and SHA-256. Frozen ledger digest `74643311faa2d67b0c3996977cccc77b6455b2d93d8db43b7a49a777d25274de`.

Only training crops receive 90-degree rotations, flips, replicated-edge translations and exposure changes. Select epoch by validation loss, temperature by validation cross entropy and threshold by validation F1 subject to ≥90% precision and ≤2% unknown acceptance. One full candidate. Freeze [validation choices](training.json) before computing test scores. Count wrong-family predictions as both FP and FN. Reject Other and low scores. No threshold changes after evaluation.

This is a historical development comparison. A fresh, independently consented device set is required. No promotion on this benchmark alone.
