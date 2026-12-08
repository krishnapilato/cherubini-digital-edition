import { useGSAP } from "@gsap/react";
import gsap from "gsap";
import { X } from "lucide-react";
import { useEffect, useId, useState, type ReactNode } from "react";
import { ENTER, EXIT } from "../motion";

interface Props {
  readonly className: string;
  /** Where the dialog comes from when it opens and goes back to when it closes. */
  readonly hidden: gsap.TweenVars;
  readonly title: string;
  readonly subtitle?: string | undefined;
  readonly actions?: ReactNode;
  /** Called once the opening animation has finished. */
  readonly onOpened?: () => void;
  readonly onClosed: () => void;
  readonly children: (close: () => void) => ReactNode;
}

// A native modal <dialog>: the browser traps focus, handles Esc, makes the page behind
// inert and gives focus back to the button that opened it. Esc normally plays the closing
// animation, but the browser may close the dialog by itself, so "close" is the single
// place where the dialog is reported as closed.
export function Modal({ className, hidden, title, subtitle, actions, onOpened, onClosed, children }: Props) {
  const [dialog, setDialog] = useState<HTMLDialogElement | null>(null);
  const titleId = useId();

  useEffect(() => {
    if (dialog && !dialog.open) dialog.showModal();
  }, [dialog]);

  const { contextSafe } = useGSAP(
    () => {
      if (dialog)
        gsap.from(dialog, {
          ...hidden,
          ...ENTER,
          onComplete: () => onOpened?.(),
        });
    },
    { dependencies: [dialog] },
  );

  const close = contextSafe(() => {
    gsap.to(dialog, {
      ...hidden,
      ...EXIT,
      overwrite: true,
      onComplete: () => dialog?.close(),
    });
  });

  // A click on the backdrop targets the <dialog> itself, outside its box. Both press and
  // release must happen there, so a drag that starts inside (e.g. selecting text) does not
  // close it. Esc is the keyboard way to do the same.
  useEffect(() => {
    if (!dialog) return;
    const isOutside = (event: MouseEvent) => {
      if (event.target !== dialog) return false;
      const box = dialog.getBoundingClientRect();
      return (
        event.clientX < box.left || event.clientX > box.right || event.clientY < box.top || event.clientY > box.bottom
      );
    };
    let pressedOutside = false;
    const onPointerDown = (event: PointerEvent) => {
      pressedOutside = isOutside(event);
    };
    const onClick = (event: MouseEvent) => {
      if (pressedOutside && isOutside(event)) close();
      pressedOutside = false;
    };
    dialog.addEventListener("pointerdown", onPointerDown);
    dialog.addEventListener("click", onClick);
    return () => {
      dialog.removeEventListener("pointerdown", onPointerDown);
      dialog.removeEventListener("click", onClick);
    };
  }, [dialog, close]);

  return (
    <dialog
      ref={setDialog}
      className={className}
      aria-labelledby={titleId}
      onCancel={(event) => {
        event.preventDefault();
        close();
      }}
      onClose={onClosed}
    >
      <header className="panel-header">
        <div>
          <h2 id={titleId}>{title}</h2>
          {subtitle && <p>{subtitle}</p>}
        </div>
        <div className="panel-actions">
          {actions}
          <button type="button" className="icon-button" aria-label="Chiudi" onClick={close}>
            <X size={18} aria-hidden="true" />
          </button>
        </div>
      </header>
      {children(close)}
    </dialog>
  );
}
