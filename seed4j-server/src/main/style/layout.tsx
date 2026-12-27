import type { ComponentChildren } from 'preact';

interface LayoutProps {
  dark?: boolean;
  children: ComponentChildren;
}

export const Layout = ({ dark, children }: LayoutProps) => (
  <html lang="en" style={dark ? 'background-color: #000;' : undefined}>
    <head>
      <meta charset="utf-8" />
      <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no" />
      <title>Tikui</title>
      <link rel="stylesheet" href="[[TIKUI_BASEPATH]]glyph/css/seed4j-icons.css" />
      <link rel="stylesheet" href="[[TIKUI_BASEPATH]]font/inter/inter.css" />
      <link href="[[TIKUI_BASEPATH]]tikui.css" rel="stylesheet" />
    </head>
    <body>{children}</body>
  </html>
);
