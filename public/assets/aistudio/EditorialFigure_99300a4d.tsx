import { useState } from 'react';
import { BookOpen } from 'lucide-react';

interface Props {
  src: string;
  alt: string;
  caption?: string;
  aspectClass?: string;
}

export function EditorialFigure({
  src,
  alt,
  caption,
  aspectClass = 'aspect-[16/9]',
}: Props) {
  const [hasError, setHasError] = useState(false);

  return (
    <figure className="w-full h-full flex flex-col">
      <div
        className={`relative w-full ${aspectClass} bg-[#EBE6DF] border border-[#E7E2D8] rounded-xl overflow-hidden flex-1`}
      >
        {!hasError ? (
          <img
            src={src}
            alt={alt}
            referrerPolicy="no-referrer"
            onError={() => setHasError(true)}
            className="w-full h-full object-cover"
          />
        ) : (
          <div className="w-full h-full flex flex-col items-center justify-center p-6 text-center bg-gradient-to-br from-[#F2EFE9] to-[#E7E2D8]">
            <BookOpen className="w-8 h-8 text-[#78716C] mb-2" aria-hidden="true" />
            <p className="text-xs font-medium text-[#57534E] max-w-xs">{alt}</p>
          </div>
        )}
      </div>
      {caption && (
        <figcaption className="text-xs font-serif italic text-[#57534E] mt-2.5 leading-relaxed">
          {caption}
        </figcaption>
      )}
    </figure>
  );
}
